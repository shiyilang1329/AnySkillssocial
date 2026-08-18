package com.yljn.business.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.domain.dto.CheckinDTO;
import com.yljn.business.order.domain.vo.OrderVO;

/**
 * 订单服务接口
 * @author Kiro
 */
public interface IOrderService {

    /**
     * 创建订单（报名通过后自动创建）
     * @param demandId 需求ID
     * @param providerId 服务方ID
     * @return 订单ID
     */
    Long createOrder(Long demandId, Long providerId);

    /**
     * 创建服务订单
     * @param serviceId 服务ID
     * @param buyerId 买家用户ID
     * @return 订单ID
     */
    Long createServiceOrder(Long serviceId, Long buyerId);

    /**
     * 获取我的订单列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param role 角色:1需求方 2服务方
     * @param status 状态
     * @return 订单列表
     */
    Page<OrderVO> getMyOrders(Long userId, Integer page, Integer size, Integer role, Integer status);

    /**
     * 获取订单详情
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 订单详情
     */
    OrderVO getOrderDetail(Long userId, Long orderId);

    /**
     * 打卡
     * @param userId 用户ID
     * @param dto 打卡信息
     */
    void checkin(Long userId, CheckinDTO dto);

    /**
     * 需求方确认完成
     * @param userId 用户ID（需求方）
     * @param orderId 订单ID
     */
    void confirmComplete(Long userId, Long orderId);

    /**
     * 取消订单
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param reason 取消原因
     */
    void cancelOrder(Long userId, Long orderId, String reason);

    /**
     * 标记服务方违约并处理退款（订单业务核心，供后台标记与申诉审核共用）。
     * 将订单置为已违约(status=5)，释放需求方冻结的订单金额（解冻回可用，避免重复打款/冻结孤儿），
     * 返还需求订单的解锁权益，累加服务方违约次数（达上限永久封号），并通知双方。
     * 仅适用于未结算(status&lt;3)的订单。
     * @param orderId 订单ID
     * @param reason 违约原因
     */
    void handleProviderViolation(Long orderId, String reason);
}
