package com.yljn.business.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.order.service.IAdminOrderService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 管理端订单服务实现。
 */
@Slf4j
@Service
public class AdminOrderServiceImpl implements IAdminOrderService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;
    private static final int MAX_VIOLATIONS_BEFORE_BAN = 3;
    private static final int MESSAGE_TYPE_SYSTEM = 1;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IMessageService messageService;

    @Override
    public Page<Order> getOrderList(Integer page, Integer size, Integer status, Integer orderType, Long userId, String keyword) {
        if (status != null && (status < 0 || status > 5)) {
            throw new BizException("订单状态参数错误");
        }
        if (orderType != null && orderType != 1 && orderType != 2) {
            throw new BizException("订单类型参数错误");
        }
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<Order> orderPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (orderType != null) {
            wrapper.eq(Order::getOrderType, orderType);
        }
        if (userId != null) {
            wrapper.and(item -> item
                    .eq(Order::getDemanderId, userId)
                    .or()
                    .eq(Order::getProviderId, userId));
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Order::getOrderNo, keyword.trim());
        }

        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(orderPage, wrapper);
        fillUserNicknames(result.getRecords());
        return result;
    }

    private void fillUserNicknames(List<Order> orders) {
        if (orders == null || orders.isEmpty()) return;
        List<Long> userIds = orders.stream()
                .flatMap(o -> Stream.of(o.getDemanderId(), o.getProviderId()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) return;
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> nicknameMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getPhone() != null ? u.getPhone() : "用户" + u.getId()));
        for (Order o : orders) {
            o.setDemanderNickname(nicknameMap.getOrDefault(o.getDemanderId(), "用户" + o.getDemanderId()));
            o.setProviderNickname(nicknameMap.getOrDefault(o.getProviderId(), "用户" + o.getProviderId()));
        }
    }

    @Override
    public Order getOrderDetail(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        fillUserNicknames(List.of(order));
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markProviderViolation(Long orderId, String reason) {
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

        // 2. 退还需求方已支付的订单金额
        if (order.getAmount() != null && order.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            try {
                accountService.creditCash(demanderId, order.getAmount(),
                        "order_violation_refund", orderId,
                        "服务方违约退款：" + order.getOrderNo());
            } catch (Exception e) {
                log.warn("服务方违约退款失败: demanderId={}, amount={}", demanderId, order.getAmount());
            }
        }

        // 3. 退还需求方解锁权益（如果是需求订单，返还1次解锁）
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

        // 4. 服务方警告 +1
        User provider = userMapper.selectById(providerId);
        if (provider != null) {
            int currentViolations = (provider.getViolationCount() == null ? 0 : provider.getViolationCount()) + 1;
            provider.setViolationCount(currentViolations);

            if (currentViolations >= MAX_VIOLATIONS_BEFORE_BAN) {
                // 3次以上永久封号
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
}
