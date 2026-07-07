package com.yljn.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.dto.AdminUserAuthAuditDTO;
import com.yljn.system.domain.vo.UserAuthVO;
import com.yljn.system.service.IAdminOperationLogService;
import com.yljn.system.service.IAdminUserAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端用户认证审核Controller。
 */
@Tag(name = "管理端-认证审核", description = "用户认证记录查询与审核")
@RestController
@RequestMapping("/api/admin/user-auth")
public class AdminUserAuthController {

    @Autowired
    private IAdminUserAuthService adminUserAuthService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "认证审核列表")
    @GetMapping("/list")
    public Result<Page<UserAuthVO>> getAuthList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待审 1通过 2驳回") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "认证类型:1实名 2车产 3房产 4达人") @RequestParam(value = "authType", required = false) Integer authType,
            @Parameter(description = "用户ID") @RequestParam(value = "userId", required = false) Long userId,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminUserAuthService.getAuthList(page, size, status, authType, userId));
    }

    @Operation(summary = "认证审核详情")
    @GetMapping("/{id}")
    public Result<UserAuthVO> getAuthDetail(
            @Parameter(description = "认证记录ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminUserAuthService.getAuthDetail(id));
    }

    @Operation(summary = "审核认证", description = "status:1通过 2驳回")
    @PostMapping("/{id}/audit")
    public Result<?> auditAuth(
            @Parameter(description = "认证记录ID") @PathVariable("id") Long id,
            @Valid @RequestBody AdminUserAuthAuditDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminUserAuthService.auditAuth(id, dto);
        operationLogService.record(adminId, "认证审核", dto.getStatus() == 1 ? "通过认证" : "驳回认证", "user_auth", id, dto.getAuditRemark());
        return Result.success("操作成功");
    }

    private Long requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        return userId;
    }
}
