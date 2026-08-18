package com.yljn.business.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.order.service.IAdminOrderService;
import com.yljn.business.order.service.IOrderService;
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

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IOrderService orderService;

    @Override
    public Page<Order> getOrderList(Integer page, Integer size, Integer status, Integer orderType, Long userId, String keyword) {
        if (status != null && (status < 0 || status > 6)) {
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
        // 退款与违约处理统一交由订单业务核心，保证后台标记与申诉审核共用同一逻辑（含 creditCash→unfreezeAmount 修正）
        orderService.handleProviderViolation(orderId, reason);
    }
}
