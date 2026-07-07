package com.yljn.business.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.domain.entity.Order;

/**
 * 管理端订单服务。
 */
public interface IAdminOrderService {

    Page<Order> getOrderList(Integer page, Integer size, Integer status, Integer orderType, Long userId, String keyword);

    Order getOrderDetail(Long id);

    /**
     * 标记服务方违约（未到场/未打卡/虚假信息）
     * @param orderId 订单ID
     * @param reason 违约原因
     */
    void markProviderViolation(Long orderId, String reason);
}
