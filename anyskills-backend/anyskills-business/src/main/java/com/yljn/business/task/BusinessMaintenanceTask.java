package com.yljn.business.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.report.domain.entity.Report;
import com.yljn.business.report.mapper.ReportMapper;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 业务维护定时任务，处理不会引发财务流转的过期状态。
 */
@Slf4j
@Component
public class BusinessMaintenanceTask {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private ReportMapper reportMapper;

    @Value("${yljn.order.auto-confirm-hours:72}")
    private int autoConfirmHours;

    @Value("${yljn.order.auto-pending-timeout-hours:72}")
    private int autoPendingTimeoutHours;

    @Value("${yljn.order.auto-servicing-timeout-hours:72}")
    private int autoServicingTimeoutHours;

    private static final int MESSAGE_TYPE_ORDER = 2;

    /**
     * 每小时清理一次已过期的非永久会员。
     */
    @Scheduled(cron = "0 5 * * * ?")
    public void expireMembers() {
        LocalDateTime now = LocalDateTime.now();
        int count = userMapper.update(null, new LambdaUpdateWrapper<User>()
                .set(User::getMemberLevel, 0)
                .set(User::getMemberExpire, null)
                .set(User::getUpdateTime, now)
                .gt(User::getMemberLevel, 0)
                .isNotNull(User::getMemberExpire)
                .le(User::getMemberExpire, now));
        if (count > 0) {
            log.info("会员到期降级完成: count={}", count);
        }
    }

    /**
     * 每十分钟取消过期置顶，避免列表长期显示过期推广位。
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void expireTopItems() {
        LocalDateTime now = LocalDateTime.now();
        int demandCount = demandMapper.update(null, new LambdaUpdateWrapper<Demand>()
                .set(Demand::getIsTop, 0)
                .set(Demand::getTopExpireTime, null)
                .set(Demand::getUpdateTime, now)
                .eq(Demand::getIsTop, 1)
                .isNotNull(Demand::getTopExpireTime)
                .le(Demand::getTopExpireTime, now));

        int serviceCount = skillServiceMapper.update(null, new LambdaUpdateWrapper<SkillService>()
                .set(SkillService::getIsTop, 0)
                .set(SkillService::getTopExpireTime, null)
                .set(SkillService::getUpdateTime, now)
                .eq(SkillService::getIsTop, 1)
                .isNotNull(SkillService::getTopExpireTime)
                .le(SkillService::getTopExpireTime, now));

        if (demandCount > 0 || serviceCount > 0) {
            log.info("置顶到期清理完成: demands={}, services={}", demandCount, serviceCount);
        }
    }

    /**
     * 已完成双方结束打卡的订单，需求方长时间未确认时自动结算。
     */
    @Scheduled(cron = "0 15 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void autoConfirmTimeoutOrders() {
        if (autoConfirmHours <= 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusHours(autoConfirmHours);
        List<Order> orders = orderMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 2)
                .eq(Order::getDemanderCheckout, 1)
                .eq(Order::getProviderCheckout, 1)
                .and(w -> w.le(Order::getUpdateTime, cutoff)
                        .or(o -> o.isNull(Order::getUpdateTime).le(Order::getCreateTime, cutoff)))
                .orderByAsc(Order::getUpdateTime)
                .last("limit 100"));

        int settled = 0;
        for (Order order : orders) {
            // 存在待处理申诉(status=0, 目标为订单)时暂停自动确认，避免争议订单被结算给服务方；
            // 申诉处理完成后（通过→置status=5 / 驳回→无待处理申诉）计时自动恢复。
            long pendingAppeal = reportMapper.selectCount(new LambdaQueryWrapper<Report>()
                    .eq(Report::getTargetType, 3)
                    .eq(Report::getTargetId, order.getId())
                    .eq(Report::getStatus, 0));
            if (pendingAppeal > 0) {
                continue;
            }

            int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                    .set(Order::getStatus, 3)
                    .set(Order::getSettleTime, now)
                    .set(Order::getUpdateTime, now)
                    .eq(Order::getId, order.getId())
                    .eq(Order::getStatus, 2));
            if (rows == 0) {
                continue;
            }

            decreaseDemandFrozenAmount(order);
            accountService.settleFrozenAmount(
                    order.getDemanderId(),
                    order.getAmount(),
                    order.getOrderType() == 1 ? "demand_order_settle" : "service_order_settle",
                    order.getId(),
                    "订单超时自动结算：" + order.getOrderNo()
            );
            accountService.creditPoints(
                    order.getProviderId(),
                    order.getProviderIncome(),
                    "order_income",
                    order.getId(),
                    "订单收入：" + order.getOrderNo()
            );
            messageService.createMessage(
                    order.getProviderId(),
                    MESSAGE_TYPE_ORDER,
                    "订单已自动完成",
                    "订单超过确认时限，平台已自动完成并结算收入：" + order.getOrderNo(),
                    "/pages/order/detail?id=" + order.getId()
            );
            messageService.createMessage(
                    order.getDemanderId(),
                    MESSAGE_TYPE_ORDER,
                    "订单已自动完成",
                    "订单超过确认时限，平台已自动完成：" + order.getOrderNo(),
                    "/pages/order/detail?id=" + order.getId()
            );
            settled++;
        }

        if (settled > 0) {
            log.info("超时待确认订单自动结算完成: count={}, cutoff={}", settled, cutoff);
        }
    }

    /**
     * 待打卡订单超时未开始服务，自动取消并退款，避免资金长期冻结。
     * 服务尚未真正发生，仅释放需求方冻结金额，不存在错误打款风险。
     */
    @Scheduled(cron = "0 25 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelPendingOrders() {
        if (autoPendingTimeoutHours <= 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusHours(autoPendingTimeoutHours);
        List<Order> orders = orderMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0)
                .and(w -> w.le(Order::getUpdateTime, cutoff)
                        .or(o -> o.isNull(Order::getUpdateTime).le(Order::getCreateTime, cutoff)))
                .orderByAsc(Order::getUpdateTime)
                .last("limit 100"));

        int cancelled = 0;
        for (Order order : orders) {
            int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                    .set(Order::getStatus, 4)
                    .set(Order::getUpdateTime, now)
                    .eq(Order::getId, order.getId())
                    .eq(Order::getStatus, 0));
            if (rows == 0) {
                continue;
            }

            accountService.unfreezeAmount(
                    order.getDemanderId(),
                    order.getAmount(),
                    order.getOrderType() == 1 ? "demand_order_cancel" : "service_order_cancel",
                    order.getId()
            );
            if (order.getOrderType() != null && order.getOrderType() == 1) {
                decreaseDemandFrozenAmount(order);
            }
            messageService.createMessage(
                    order.getDemanderId(),
                    MESSAGE_TYPE_ORDER,
                    "订单已自动取消",
                    "订单长时间未开始服务，平台已自动取消并退款：" + order.getOrderNo(),
                    "/pages/order/detail?id=" + order.getId()
            );
            messageService.createMessage(
                    order.getProviderId(),
                    MESSAGE_TYPE_ORDER,
                    "订单已自动取消",
                    "订单长时间未开始服务，平台已自动取消：" + order.getOrderNo(),
                    "/pages/order/detail?id=" + order.getId()
            );
            cancelled++;
        }

        if (cancelled > 0) {
            log.info("超时待打卡订单自动取消完成: count={}, cutoff={}", cancelled, cutoff);
        }
    }

    /**
     * 服务中订单超时未完成双方结束打卡，自动补齐结束打卡标记并进入待确认，
     * 后续由 autoConfirmTimeoutOrders 负责的超时自动结算完成打款。
     * 进入服务中(status=1)意味着双方已在现场开始打卡，服务大概率已发生，故推进而非取消。
     */
    @Scheduled(cron = "0 35 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void autoCompleteServicingOrders() {
        if (autoServicingTimeoutHours <= 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.minusHours(autoServicingTimeoutHours);
        List<Order> orders = orderMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 1)
                .and(w -> w.le(Order::getUpdateTime, cutoff)
                        .or(o -> o.isNull(Order::getUpdateTime).le(Order::getCreateTime, cutoff)))
                .orderByAsc(Order::getUpdateTime)
                .last("limit 100"));

        int advanced = 0;
        for (Order order : orders) {
            int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                    .set(Order::getStatus, 2)
                    .set(Order::getDemanderCheckout, 1)
                    .set(Order::getProviderCheckout, 1)
                    .set(Order::getUpdateTime, now)
                    .eq(Order::getId, order.getId())
                    .eq(Order::getStatus, 1));
            if (rows == 0) {
                continue;
            }

            messageService.createMessage(
                    order.getDemanderId(),
                    MESSAGE_TYPE_ORDER,
                    "订单已自动进入待确认",
                    "订单服务超时未完成结束打卡，平台已自动完成并等待确认：" + order.getOrderNo(),
                    "/pages/order/detail?id=" + order.getId()
            );
            messageService.createMessage(
                    order.getProviderId(),
                    MESSAGE_TYPE_ORDER,
                    "订单已自动进入待确认",
                    "订单服务超时未完成结束打卡，平台已自动完成并等待确认：" + order.getOrderNo(),
                    "/pages/order/detail?id=" + order.getId()
            );
            advanced++;
        }

        if (advanced > 0) {
            log.info("超时服务中订单自动补齐结束打卡完成: count={}, cutoff={}", advanced, cutoff);
        }
    }

    private void decreaseDemandFrozenAmount(Order order) {
        if (order.getOrderType() == null || order.getOrderType() != 1) {
            return;
        }
        Demand demand = demandMapper.selectById(order.getSourceId());
        if (demand == null) {
            return;
        }
        BigDecimal frozenAmount = demand.getFrozenAmount() == null ? BigDecimal.ZERO : demand.getFrozenAmount();
        demand.setFrozenAmount(frozenAmount.subtract(order.getAmount()).max(BigDecimal.ZERO));
        demand.setUpdateTime(LocalDateTime.now());
        demandMapper.updateById(demand);
    }
}
