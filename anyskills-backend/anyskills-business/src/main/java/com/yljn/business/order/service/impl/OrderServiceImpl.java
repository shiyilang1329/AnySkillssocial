package com.yljn.business.order.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.evaluation.domain.entity.Evaluation;
import com.yljn.business.evaluation.domain.vo.EvaluationVO;
import com.yljn.business.evaluation.mapper.EvaluationMapper;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.dto.CheckinDTO;
import com.yljn.business.order.domain.entity.CheckinRecord;
import com.yljn.business.order.domain.vo.CheckinRecordVO;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.domain.vo.OrderVO;
import com.yljn.business.order.mapper.CheckinRecordMapper;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.order.service.IOrderService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CheckinRecordMapper checkinRecordMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.10"); // 平台佣金10%
    private static final int MESSAGE_TYPE_ORDER = 2;
    private static final int MESSAGE_TYPE_SYSTEM = 1;
    private static final int MAX_VIOLATIONS_BEFORE_BAN = 3;
    private static final double MAX_CHECKIN_DISTANCE_METERS = 500.0;
    private static final double EARTH_RADIUS_METERS = 6371000.0;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long demandId, Long providerId) {
        // 查询需求
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }

        // 检查是否已存在订单
        Order existed = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getSourceId, demandId)
                .eq(Order::getProviderId, providerId)
                .eq(Order::getOrderType, 1)
                .last("limit 1"));

        if (existed != null) {
            log.warn("订单已存在: demandId={}, providerId={}, orderId={}", demandId, providerId, existed.getId());
            return existed.getId();
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNo("O" + IdUtil.getSnowflakeNextIdStr());
        order.setOrderType(1); // 需求订单
        order.setSourceId(demandId);
        order.setDemanderId(demand.getUserId());
        order.setProviderId(providerId);
        order.setAmount(demand.getRewardAmount());

        // 计算佣金和实际收入
        BigDecimal commission = demand.getRewardAmount().multiply(COMMISSION_RATE);
        order.setCommission(commission);
        order.setProviderIncome(demand.getRewardAmount().subtract(commission));

        order.setStatus(0); // 待打卡
        order.setDemanderCheckin(0);
        order.setProviderCheckin(0);
        order.setDemanderCheckout(0);
        order.setProviderCheckout(0);

        // 设置积分解冻时间（7天后）
        order.setUnfreezeTime(LocalDateTime.now().plusDays(7));

        orderMapper.insert(order);

        accountService.freezeAmount(demand.getUserId(), order.getAmount(), "demand_order", order.getId());
        demand.setFrozenAmount((demand.getFrozenAmount() == null ? BigDecimal.ZERO : demand.getFrozenAmount()).add(order.getAmount()));
        demandMapper.updateById(demand);

        log.info("创建订单成功: orderId={}, orderNo={}, demandId={}, providerId={}",
                order.getId(), order.getOrderNo(), demandId, providerId);

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createServiceOrder(Long serviceId, Long buyerId) {
        SkillService service = skillServiceMapper.selectById(serviceId);
        if (service == null || service.getStatus() == null || service.getStatus() != 1) {
            throw new BizException("服务不存在或已下架");
        }
        if (service.getUserId().equals(buyerId)) {
            throw new BizException("不能购买自己发布的服务");
        }
        if (userBlockService.isBlockedBetween(buyerId, service.getUserId())) {
            throw new BizException("当前无法购买该服务");
        }

        Order activeOrder = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderType, 2)
                .eq(Order::getSourceId, serviceId)
                .eq(Order::getDemanderId, buyerId)
                .eq(Order::getProviderId, service.getUserId())
                .in(Order::getStatus, 0, 1, 2)
                .orderByDesc(Order::getCreateTime)
                .last("limit 1"));
        if (activeOrder != null) {
            log.warn("服务订单已存在: serviceId={}, buyerId={}, orderId={}",
                    serviceId, buyerId, activeOrder.getId());
            return activeOrder.getId();
        }

        Order order = new Order();
        order.setOrderNo("O" + IdUtil.getSnowflakeNextIdStr());
        order.setOrderType(2);
        order.setSourceId(serviceId);
        order.setDemanderId(buyerId);
        order.setProviderId(service.getUserId());
        order.setAmount(service.getPrice());

        BigDecimal commission = service.getPrice().multiply(COMMISSION_RATE);
        order.setCommission(commission);
        order.setProviderIncome(service.getPrice().subtract(commission));
        order.setStatus(0);
        order.setDemanderCheckin(0);
        order.setProviderCheckin(0);
        order.setDemanderCheckout(0);
        order.setProviderCheckout(0);
        order.setUnfreezeTime(LocalDateTime.now().plusDays(7));

        orderMapper.insert(order);

        accountService.freezeAmount(buyerId, order.getAmount(), "service_order", order.getId());

        service.setOrderCount((service.getOrderCount() == null ? 0 : service.getOrderCount()) + 1);
        skillServiceMapper.updateById(service);

        messageService.createMessage(
                service.getUserId(),
                MESSAGE_TYPE_ORDER,
                "收到新的服务订单",
                "有人购买了你的服务：" + service.getTitle(),
                "/pages/order/detail?id=" + order.getId()
        );
        messageService.createMessage(
                buyerId,
                MESSAGE_TYPE_ORDER,
                "服务订单已创建",
                "你已成功下单：" + service.getTitle(),
                "/pages/order/detail?id=" + order.getId()
        );

        log.info("创建服务订单成功: orderId={}, orderNo={}, serviceId={}, buyerId={}, providerId={}",
                order.getId(), order.getOrderNo(), serviceId, buyerId, service.getUserId());

        return order.getId();
    }

    @Override
    public Page<OrderVO> getMyOrders(Long userId, Integer page, Integer size, Integer role, Integer status) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateRole(role);
        validateOrderStatus(status);
        Page<Order> orderPage = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        // 角色筛选
        if (role != null) {
            if (role == 1) {
                wrapper.eq(Order::getDemanderId, userId);
            } else if (role == 2) {
                wrapper.eq(Order::getProviderId, userId);
            }
        } else {
            // 查询全部（需求方或服务方）
            wrapper.and(w -> w.eq(Order::getDemanderId, userId).or().eq(Order::getProviderId, userId));
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> result = orderMapper.selectPage(orderPage, wrapper);

        // 转换为VO
        Page<OrderVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        List<OrderVO> voList = result.getRecords().stream()
                .map(order -> convertToVO(order, userId))
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }

        // 验证权限
        if (!order.getDemanderId().equals(userId) && !order.getProviderId().equals(userId)) {
            throw new BizException("无权限查看该订单");
        }

        return convertToVO(order, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkin(Long userId, CheckinDTO dto) {
        // 查询订单
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }

        // 验证权限
        if (!order.getDemanderId().equals(userId) && !order.getProviderId().equals(userId)) {
            throw new BizException("无权限操作该订单");
        }

        // 判断角色
        boolean isDemander = order.getDemanderId().equals(userId);
        boolean isProvider = order.getProviderId().equals(userId);
        int status = order.getStatus() == null ? -1 : order.getStatus();

        // 验证订单状态
        if (dto.getCheckinType() == 1) { // 开始打卡
            if ((status == 0 || status == 1) && ((isDemander && isChecked(order.getDemanderCheckin()))
                    || (isProvider && isChecked(order.getProviderCheckin())))) {
                log.warn("开始打卡已完成，跳过重复打卡: userId={}, orderId={}", userId, order.getId());
                return;
            }
            if (status != 0 && status != 1) {
                throw new BizException("订单状态不允许开始打卡");
            }

        } else if (dto.getCheckinType() == 2) { // 结束打卡
            if ((status == 1 || status == 2) && ((isDemander && isChecked(order.getDemanderCheckout()))
                    || (isProvider && isChecked(order.getProviderCheckout())))) {
                log.warn("结束打卡已完成，跳过重复打卡: userId={}, orderId={}", userId, order.getId());
                return;
            }
            if (status != 1) {
                throw new BizException("订单状态不允许结束打卡");
            }

            // 若开始打卡标记缺失（兼容脏数据），自动补上
            if (isDemander && !isChecked(order.getDemanderCheckin())) {
                log.warn("订单{}需求方开始打卡标记缺失，自动补齐", order.getId());
                order.setDemanderCheckin(1);
            }
            if (isProvider && !isChecked(order.getProviderCheckin())) {
                log.warn("订单{}服务方开始打卡标记缺失，自动补齐", order.getId());
                order.setProviderCheckin(1);
            }
        } else {
            throw new BizException("打卡类型不正确");
        }

        validateCheckinDistance(order, dto);

        // 创建打卡记录
        CheckinRecord record = new CheckinRecord();
        BeanUtils.copyProperties(dto, record);
        record.setUserId(userId);
        checkinRecordMapper.insert(record);

        // 更新订单打卡状态
        if (dto.getCheckinType() == 1) { // 开始打卡
            if (isDemander) {
                order.setDemanderCheckin(1);
            } else {
                order.setProviderCheckin(1);
            }

            // 双方都完成开始打卡，订单状态变为服务中
            if (isChecked(order.getDemanderCheckin()) && isChecked(order.getProviderCheckin())) {
                order.setStatus(1); // 服务中
            }

        } else if (dto.getCheckinType() == 2) { // 结束打卡
            if (isDemander) {
                order.setDemanderCheckout(1);
            } else {
                order.setProviderCheckout(1);
            }

            // 双方都完成结束打卡，订单状态变为待确认
            if (isChecked(order.getDemanderCheckout()) && isChecked(order.getProviderCheckout())) {
                order.setStatus(2); // 待确认
            }
        }

        orderMapper.updateById(order);

        log.info("打卡成功: userId={}, orderId={}, checkinType={}", userId, dto.getOrderId(), dto.getCheckinType());
    }

    private void validateCheckinDistance(Order order, CheckinDTO dto) {
        BigDecimal targetLongitude = null;
        BigDecimal targetLatitude = null;

        if (order.getOrderType() != null && order.getOrderType() == 1) {
            Demand demand = demandMapper.selectById(order.getSourceId());
            if (demand != null) {
                targetLongitude = demand.getLongitude();
                targetLatitude = demand.getLatitude();
            }
        } else if (order.getOrderType() != null && order.getOrderType() == 2) {
            SkillService service = skillServiceMapper.selectById(order.getSourceId());
            if (service != null) {
                targetLongitude = service.getLongitude();
                targetLatitude = service.getLatitude();
            }
        }

        if (targetLongitude == null || targetLatitude == null) {
            throw new BizException("服务地点位置信息缺失，无法校验打卡位置，请联系客服或重新发布需求/服务");
        }

        double distance = calculateDistanceMeters(
                targetLatitude.doubleValue(),
                targetLongitude.doubleValue(),
                dto.getLatitude().doubleValue(),
                dto.getLongitude().doubleValue()
        );
        if (distance > MAX_CHECKIN_DISTANCE_METERS) {
            throw new BizException("当前位置距离服务地点超过500米，请到达现场后再打卡");
        }
    }

    private double calculateDistanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }

    private boolean isChecked(Integer value) {
        return value != null && value == 1;
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size, int maxSize) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, maxSize);
    }

    private void validateRole(Integer role) {
        if (role != null && role != 1 && role != 2) {
            throw new BizException("订单角色筛选错误");
        }
    }

    private void validateOrderStatus(Integer status) {
        if (status != null && (status < 0 || status > 6)) {
            throw new BizException("订单状态错误");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmComplete(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }

        // 验证权限（仅需求方可确认）
        if (!order.getDemanderId().equals(userId)) {
            throw new BizException("只有需求方可以确认完成");
        }

        if (order.getStatus() != null && order.getStatus() == 3) {
            log.warn("订单已确认完成，跳过重复确认: orderId={}, demanderId={}", orderId, userId);
            return;
        }

        if (order.getStatus() == null || order.getStatus() != 2) {
            throw new BizException("订单状态不允许确认完成");
        }

        // 更新订单状态
        order.setStatus(3); // 已完成
        order.setSettleTime(LocalDateTime.now());
        orderMapper.updateById(order);

        decreaseDemandFrozenAmount(order);

        accountService.settleFrozenAmount(
                order.getDemanderId(),
                order.getAmount(),
                order.getOrderType() == 1 ? "demand_order_settle" : "service_order_settle",
                order.getId(),
                "订单结算：" + order.getOrderNo()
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
                "订单已完成",
                "订单已由需求方确认完成，收入已结算：" + order.getOrderNo(),
                "/pages/order/detail?id=" + order.getId()
        );

        log.info("订单确认完成: orderId={}, demanderId={}", orderId, userId);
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
        demandMapper.updateById(demand);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }

        // 验证权限
        if (!order.getDemanderId().equals(userId) && !order.getProviderId().equals(userId)) {
            throw new BizException("无权限操作该订单");
        }

        if (order.getStatus() != null && order.getStatus() == 4) {
            log.warn("订单已取消，跳过重复取消: orderId={}, userId={}", orderId, userId);
            return;
        }

        // 只能取消待打卡状态的订单
        if (order.getStatus() == null || order.getStatus() != 0) {
            throw new BizException("只能取消待打卡状态的订单");
        }

        // 更新订单状态
        order.setStatus(4); // 已取消
        orderMapper.updateById(order);
        accountService.unfreezeAmount(
                order.getDemanderId(),
                order.getAmount(),
                order.getOrderType() == 1 ? "demand_order_cancel" : "service_order_cancel",
                order.getId()
        );

        if (order.getOrderType() == 1) {
            Demand demand = demandMapper.selectById(order.getSourceId());
            if (demand != null) {
                BigDecimal frozenAmount = demand.getFrozenAmount() == null ? BigDecimal.ZERO : demand.getFrozenAmount();
                demand.setFrozenAmount(frozenAmount.subtract(order.getAmount()).max(BigDecimal.ZERO));
                demandMapper.updateById(demand);
            }
        }

        Long targetUserId = order.getDemanderId().equals(userId) ? order.getProviderId() : order.getDemanderId();
        messageService.createMessage(
                targetUserId,
                MESSAGE_TYPE_ORDER,
                "订单已取消",
                "订单已被对方取消：" + order.getOrderNo(),
                "/pages/order/detail?id=" + order.getId()
        );

        log.info("取消订单: orderId={}, userId={}, reason={}", orderId, userId, reason);
    }

    /**
     * 标记服务方违约并处理退款（订单业务核心，供后台标记与申诉审核共用）。
     * 与简单取消不同：此处将订单置为已违约(status=5)，并把下单时冻结的需求方订单金额
     * 通过 unfreezeAmount 释放回可用余额（而非 creditCash 新增，避免重复打款与冻结孤儿），
     * 同时返还需求订单的解锁权益、累加服务方违约次数（达上限永久封号），并通知双方。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleProviderViolation(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() >= 3) {
            throw new BizException("当前订单状态不允许标记违约");
        }

        Long providerId = order.getProviderId();
        Long demanderId = order.getDemanderId();

        // 1. 标记订单为已违约
        order.setStatus(5);
        orderMapper.updateById(order);

        // 2. 释放需求方冻结的订单金额（下单时已 freeze，此处解冻回可用，杜绝多付/冻结孤儿）
        if (order.getAmount() != null && order.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            accountService.unfreezeAmount(demanderId, order.getAmount(),
                    "order_violation_refund", orderId);
        }

        // 3. 返还需求方解锁权益（需求订单返还 1 次解锁）
        if (order.getOrderType() != null && order.getOrderType() == 1) {
            UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                    .eq(UserRights::getUserId, demanderId));
            if (rights == null) {
                rights = new UserRights();
                rights.setUserId(demanderId);
                rights.setPublishCount(0);
                rights.setBrowseCount(0);
                rights.setUnlockCount(0);
                rights.setGeneralCount(0);
                rights.setTopCount(0);
                userRightsMapper.insert(rights);
            }
            rights.setUnlockCount((rights.getUnlockCount() == null ? 0 : rights.getUnlockCount()) + 1);
            userRightsMapper.updateById(rights);
            rightsFlowService.record(demanderId, 3, 1, 1, rights.getUnlockCount(),
                    "violation_unlock_refund", orderId,
                    "服务方违约，返还解锁权益：" + order.getOrderNo());
        }

        // 4. 服务方违约计数 + 累计封号
        User provider = userMapper.selectById(providerId);
        if (provider != null) {
            int currentViolations = (provider.getViolationCount() == null ? 0 : provider.getViolationCount()) + 1;
            provider.setViolationCount(currentViolations);
            if (currentViolations >= MAX_VIOLATIONS_BEFORE_BAN) {
                provider.setStatus(0);
                log.warn("服务方永久封号: providerId={}, violations={}", providerId, currentViolations);
                messageService.createMessage(providerId, MESSAGE_TYPE_SYSTEM,
                        "账号已被永久封禁",
                        "您因累计" + currentViolations + "次违约（" + (reason != null ? reason : "未到场/未打卡/虚假信息") + "），账号已被永久封禁。",
                        null);
            } else {
                log.info("服务方警告: providerId={}, violations={}", providerId, currentViolations);
                messageService.createMessage(providerId, MESSAGE_TYPE_SYSTEM,
                        "违约警告（第" + currentViolations + "次）",
                        "您在订单 " + order.getOrderNo() + " 中被标记违约：" + (reason != null ? reason : "未到场/未打卡/虚假信息")
                                + "。累计" + currentViolations + "次违约将被永久封号，请严格遵守平台规则。",
                        "/pages/order/detail?id=" + orderId);
            }
            userMapper.updateById(provider);
        }

        // 5. 通知需求方处理结果
        messageService.createMessage(demanderId, MESSAGE_TYPE_SYSTEM,
                "订单违约处理",
                "订单 " + order.getOrderNo() + " 的服务方已被标记违约，已退款并返还解锁权益。",
                "/pages/order/detail?id=" + orderId);

        log.info("服务方违约处理完成: orderId={}, providerId={}, violations={}, reason={}",
                orderId, providerId, provider != null ? provider.getViolationCount() : "N/A", reason);
    }

    /**
     * 转换为VO
     */
    private OrderVO convertToVO(Order order, Long currentUserId) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        // 查询需求方信息
        User demander = userMapper.selectById(order.getDemanderId());
        if (demander != null) {
            vo.setDemanderNickname(demander.getNickname());
            vo.setDemanderAvatar(demander.getAvatar());
            vo.setDemanderPhone(demander.getPhone());
        }

        // 查询服务方信息
        User provider = userMapper.selectById(order.getProviderId());
        if (provider != null) {
            vo.setProviderNickname(provider.getNickname());
            vo.setProviderAvatar(provider.getAvatar());
            vo.setProviderPhone(provider.getPhone());
        }

        // 查询需求/服务信息
        if (order.getOrderType() == 1) {
            Demand demand = demandMapper.selectById(order.getSourceId());
            if (demand != null) {
                vo.setSourceTitle(demand.getTitle());
                vo.setServiceTime(demand.getServiceTime());
                vo.setServiceAddress(demand.getServiceAddress());
                vo.setLongitude(demand.getLongitude());
                vo.setLatitude(demand.getLatitude());
            }
        } else if (order.getOrderType() == 2) {
            SkillService service = skillServiceMapper.selectById(order.getSourceId());
            if (service != null) {
                vo.setSourceTitle(service.getTitle());
                vo.setServiceAddress(service.getServiceArea());
                vo.setLongitude(service.getLongitude());
                vo.setLatitude(service.getLatitude());
            }
        }

        // 设置当前用户角色
        if (order.getDemanderId().equals(currentUserId)) {
            vo.setCurrentUserRole(1); // 需求方
        } else if (order.getProviderId().equals(currentUserId)) {
            vo.setCurrentUserRole(2); // 服务方
        }

        List<CheckinRecord> checkinRecords = checkinRecordMapper.selectList(new LambdaQueryWrapper<CheckinRecord>()
                .eq(CheckinRecord::getOrderId, order.getId())
                .orderByAsc(CheckinRecord::getCreateTime));
        vo.setCheckinRecords(checkinRecords.stream()
                .map(record -> convertCheckinRecord(record, order))
                .collect(Collectors.toList()));

        List<Evaluation> evaluations = evaluationMapper.selectList(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getOrderId, order.getId())
                .orderByAsc(Evaluation::getCreateTime));
        List<EvaluationVO> evaluationVOList = evaluations.stream()
                .map(evaluation -> convertEvaluation(evaluation, currentUserId))
                .collect(Collectors.toList());
        vo.setEvaluations(evaluationVOList);
        vo.setHasEvaluated(evaluations.stream().anyMatch(item -> item.getEvaluatorId().equals(currentUserId)));
        vo.setEvaluation(evaluations.stream()
                .filter(item -> item.getEvaluatorId().equals(currentUserId))
                .map(evaluation -> convertEvaluation(evaluation, currentUserId))
                .findFirst()
                .orElse(null));

        return vo;
    }

    private CheckinRecordVO convertCheckinRecord(CheckinRecord record, Order order) {
        CheckinRecordVO vo = new CheckinRecordVO();
        vo.setId(record.getId());
        vo.setOrderId(record.getOrderId());
        vo.setUserId(record.getUserId());
        vo.setUserRole(order.getDemanderId().equals(record.getUserId()) ? 1 : 2);
        vo.setCheckinType(record.getCheckinType());
        vo.setLongitude(record.getLongitude());
        vo.setLatitude(record.getLatitude());
        vo.setCheckinAddress(record.getAddress());
        vo.setCheckinPhoto(record.getPhotoUrl());
        vo.setCheckinTime(record.getCreateTime());
        return vo;
    }

    private EvaluationVO convertEvaluation(Evaluation evaluation, Long currentUserId) {
        EvaluationVO vo = new EvaluationVO();
        boolean anonymous = evaluation.getAnonymous() != null && evaluation.getAnonymous() == 1;
        boolean ownEvaluation = evaluation.getEvaluatorId().equals(currentUserId);
        vo.setId(evaluation.getId());
        vo.setOrderId(evaluation.getOrderId());
        vo.setEvaluatorId(anonymous && !ownEvaluation ? null : evaluation.getEvaluatorId());
        vo.setEvaluateeId(evaluation.getEvaluateeId());
        vo.setRole(evaluation.getRole());
        vo.setRating(evaluation.getRating());
        vo.setContent(evaluation.getContent());
        vo.setAnonymous(anonymous ? 1 : 0);
        vo.setCreateTime(evaluation.getCreateTime());

        User evaluator = userMapper.selectById(evaluation.getEvaluatorId());
        if (anonymous && !ownEvaluation) {
            vo.setEvaluatorNickname("匿名用户");
            vo.setEvaluatorAvatar(null);
        } else if (evaluator != null) {
            vo.setEvaluatorNickname(evaluator.getNickname());
            vo.setEvaluatorAvatar(evaluator.getAvatar());
        }
        if (evaluation.getImages() != null && !evaluation.getImages().isBlank()) {
            vo.setImages(Arrays.asList(evaluation.getImages().split(",")));
        }
        return vo;
    }
}
