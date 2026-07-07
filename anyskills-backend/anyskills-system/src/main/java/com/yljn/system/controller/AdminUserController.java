package com.yljn.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.dto.AdminUserStatusDTO;
import com.yljn.system.domain.entity.User;
import com.yljn.system.service.IAdminOperationLogService;
import com.yljn.system.service.IAdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端用户Controller。
 */
@Tag(name = "管理端-用户管理", description = "用户查询、封禁、解封")
@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private IAdminUserService adminUserService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "用户列表")
    @GetMapping("/list")
    public Result<Page<User>> getUserList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0封禁 1正常") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "昵称/手机号/邀请码") @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminUserService.getUserList(page, size, status, keyword));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    public Result<User> getUserDetail(
            @Parameter(description = "用户ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminUserService.getUserDetail(id));
    }

    @Operation(summary = "更新用户状态", description = "status:0封禁 1正常")
    @PostMapping("/{id}/status")
    public Result<?> updateUserStatus(
            @Parameter(description = "用户ID") @PathVariable("id") Long id,
            @Valid @RequestBody AdminUserStatusDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminUserService.updateUserStatus(id, dto);
        operationLogService.record(adminId, "用户管理", dto.getStatus() == 0 ? "封禁用户" : "解封用户", "user", id, "status=" + dto.getStatus());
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
