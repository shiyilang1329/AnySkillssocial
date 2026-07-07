package com.yljn.business.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.business.order.domain.dto.CheckinDTO;
import com.yljn.business.order.domain.vo.OrderVO;
import com.yljn.business.order.service.IOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 订单Controller
 * @author Kiro
 */
@Tag(name = "订单管理", description = "订单列表、订单详情、打卡、确认完成")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private IOrderService orderService;

    /**
     * 我的订单列表
     */
    @Operation(summary = "我的订单列表", description = "查看我的订单（需求方+服务方）")
    @GetMapping("/my/list")
    public Result<Page<OrderVO>> getMyOrders(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "角色:1需求方 2服务方 null全部") @RequestParam(value = "role", required = false) Integer role,
            @Parameter(description = "状态") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<OrderVO> result = orderService.getMyOrders(userId, page, size, role, status);
        return Result.success(result);
    }

    /**
     * 订单详情
     */
    @Operation(summary = "订单详情", description = "查看订单详细信息")
    @GetMapping("/{id}")
    public Result<OrderVO> getOrderDetail(
            @Parameter(description = "订单ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO detail = orderService.getOrderDetail(userId, id);
        return Result.success(detail);
    }

    /**
     * 打卡
     */
    @Operation(summary = "打卡", description = "开始打卡或结束打卡")
    @PostMapping("/checkin")
    public Result<?> checkin(
            @Validated @RequestBody CheckinDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.checkin(userId, dto);
        return Result.success("打卡成功");
    }

    /**
     * 需求方确认完成
     */
    @Operation(summary = "确认完成", description = "需求方确认服务完成")
    @PostMapping("/{id}/confirm")
    public Result<?> confirmComplete(
            @Parameter(description = "订单ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.confirmComplete(userId, id);
        return Result.success("已确认完成");
    }

    /**
     * 取消订单
     */
    @Operation(summary = "取消订单", description = "取消订单（仅待打卡状态）")
    @PostMapping("/{id}/cancel")
    public Result<?> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable("id") Long id,
            @Parameter(description = "取消原因") @RequestParam(value = "reason", required = false) String reason,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(userId, id, reason != null ? reason : "用户主动取消");
        return Result.success("订单已取消");
    }
}
