package com.yljn.business.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.domain.dto.RefundApplyCreateDTO;
import com.yljn.business.order.domain.dto.RefundAuditDTO;
import com.yljn.business.order.domain.entity.RefundApply;
import com.yljn.business.order.service.IAdminRefundService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.utils.AdminAuth;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端退款Controller。仅超级管理员可访问。
 */
@Tag(name = "管理端-退款管理", description = "退款申请查询、代发起、审核退款与驳回")
@RestController
@RequestMapping("/api/admin/refund")
public class AdminRefundController {

    @Autowired
    private IAdminRefundService adminRefundService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "退款申请列表")
    @GetMapping("/list")
    public Result<Page<RefundApply>> getRefundList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待审核 1已退款 2已驳回") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "订单编号") @RequestParam(value = "orderNo", required = false) String orderNo,
            @Parameter(description = "申请人用户ID") @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "关键词(订单编号/退款原因)") @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request
    ) {
        requireSuperAdmin(request);
        return Result.success(adminRefundService.getRefundList(page, size, status, orderNo, userId, keyword));
    }

    @Operation(summary = "退款申请详情")
    @GetMapping("/{id}")
    public Result<RefundApply> getRefundDetail(
            @Parameter(description = "退款申请ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireSuperAdmin(request);
        return Result.success(adminRefundService.getRefundDetail(id));
    }

    @Operation(summary = "代发起退款申请", description = "由管理台为指定订单创建退款申请，申请人取订单需求方")
    @PostMapping("/create")
    public Result<RefundApply> createRefund(
            @Parameter(description = "创建参数") @Valid @RequestBody RefundApplyCreateDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        RefundApply apply = adminRefundService.createRefundApply(dto);
        operationLogService.record(adminId, "退款管理", "代发起退款", "refund", apply.getId(), "orderId=" + dto.getOrderId());
        return Result.success(apply);
    }

    @Operation(summary = "审核退款", description = "action:1退款（通过） 2驳回")
    @PostMapping("/{id}/audit")
    public Result<?> auditRefund(
            @Parameter(description = "退款申请ID") @PathVariable("id") Long id,
            @Parameter(description = "审核参数") @Valid @RequestBody RefundAuditDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        adminRefundService.auditRefund(adminId, id, dto);
        operationLogService.record(adminId, "退款管理", dto.getAction() == 1 ? "退款通过" : "退款驳回", "refund", id, "action=" + dto.getAction());
        return Result.success("操作成功");
    }

    private Long requireSuperAdmin(HttpServletRequest request) {
        return AdminAuth.requireSuperAdmin(request);
    }
}
