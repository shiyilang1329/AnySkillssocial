package com.yljn.business.payment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.dto.WithdrawAuditDTO;
import com.yljn.business.payment.domain.entity.Withdraw;
import com.yljn.business.payment.service.IAdminWithdrawService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端提现Controller。
 */
@Tag(name = "管理端-提现审核", description = "提现申请查询、审核、完成、驳回")
@RestController
@RequestMapping("/api/admin/withdraw")
public class AdminWithdrawController {

    @Autowired
    private IAdminWithdrawService adminWithdrawService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "提现申请列表")
    @GetMapping("/list")
    public Result<Page<Withdraw>> getWithdrawList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待审 1通过 2完成 3驳回") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "账户类型:1现金 2积分") @RequestParam(value = "accountType", required = false) Integer accountType,
            @Parameter(description = "用户ID") @RequestParam(value = "userId", required = false) Long userId,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminWithdrawService.getWithdrawList(page, size, status, accountType, userId));
    }

    @Operation(summary = "提现申请详情")
    @GetMapping("/{id}")
    public Result<Withdraw> getWithdrawDetail(
            @Parameter(description = "提现申请ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminWithdrawService.getWithdrawDetail(id));
    }

    @Operation(summary = "审核提现", description = "action:1通过 2完成 3驳回")
    @PostMapping("/{id}/audit")
    public Result<?> auditWithdraw(
            @Parameter(description = "提现申请ID") @PathVariable("id") Long id,
            @Valid @RequestBody WithdrawAuditDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminWithdrawService.auditWithdraw(id, dto);
        operationLogService.record(adminId, "提现审核", resolveWithdrawAction(dto.getAction()), "withdraw", id, "action=" + dto.getAction());
        return Result.success("操作成功");
    }

    private Long requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        return userId;
    }

    private String resolveWithdrawAction(Integer action) {
        if (action != null && action == 1) return "通过提现";
        if (action != null && action == 2) return "完成提现";
        if (action != null && action == 3) return "驳回提现";
        return "审核提现";
    }
}
