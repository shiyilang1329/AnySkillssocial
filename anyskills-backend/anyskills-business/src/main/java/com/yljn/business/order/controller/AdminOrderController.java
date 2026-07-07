package com.yljn.business.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.service.IAdminOrderService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端订单Controller。
 */
@Tag(name = "管理端-订单管理", description = "订单查询")
@RestController
@RequestMapping("/api/admin/order")
public class AdminOrderController {

    @Autowired
    private IAdminOrderService adminOrderService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "订单列表")
    @GetMapping("/list")
    public Result<Page<Order>> getOrderList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待打卡 1服务中 2待确认 3已完成 4已取消 5已违约") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "订单类型:1需求订单 2服务订单") @RequestParam(value = "orderType", required = false) Integer orderType,
            @Parameter(description = "相关用户ID") @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "订单编号关键词") @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminOrderService.getOrderList(page, size, status, orderType, userId, keyword));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(
            @Parameter(description = "订单ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminOrderService.getOrderDetail(id));
    }

    @Operation(summary = "标记服务方违约")
    @PostMapping("/{id}/violation")
    public Result<Void> markViolation(
            @Parameter(description = "订单ID") @PathVariable("id") Long id,
            @Parameter(description = "违约原因") @RequestParam(value = "reason", required = false) String reason,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminOrderService.markProviderViolation(id, reason);
        operationLogService.record(adminId, "订单管理", "标记违约", "order", id, reason);
        return Result.success(null);
    }

    private Long requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        return userId;
    }
}
