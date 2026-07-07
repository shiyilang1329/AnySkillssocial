package com.yljn.business.task;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.payment.service.IAccountService;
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

    @Value("${yljn.order.auto-confirm-hours:72}")
    private int autoConfirmHours;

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
