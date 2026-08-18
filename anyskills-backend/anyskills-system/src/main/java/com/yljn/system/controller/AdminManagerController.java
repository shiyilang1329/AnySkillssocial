package com.yljn.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.utils.AdminAuth;
import com.yljn.system.domain.entity.AdminUser;
import com.yljn.system.service.IAdminAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端「管理员管理」Controller（仅超级管理员可访问）。
 */
@Tag(name = "管理端-管理员管理", description = "超级管理员专用：管理员增删改、改角色、禁用、重置密码")
@RestController
@RequestMapping("/api/admin/manager")
public class AdminManagerController {

    @Autowired
    private IAdminAuthService adminAuthService;

    @Operation(summary = "管理员列表")
    @GetMapping("/list")
    public Result<Page<AdminUser>> list(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "role", required = false) Integer role,
            @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request) {
        AdminAuth.requireSuperAdmin(request);
        return Result.success(adminAuthService.listAdmins(page, size, role, keyword));
    }

    @Operation(summary = "新增管理员")
    @PostMapping
    public Result<Long> create(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("role") Integer role,
            HttpServletRequest request) {
        AdminAuth.requireSuperAdmin(request);
        Long id = adminAuthService.createAdmin(username, password, role);
        return Result.success(id);
    }

    @Operation(summary = "修改角色/状态")
    @PutMapping("/{id}")
    public Result<?> update(
            @PathVariable("id") Long id,
            @RequestParam(value = "role", required = false) Integer role,
            @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request) {
        Long operatorId = AdminAuth.requireSuperAdmin(request);
        adminAuthService.updateAdmin(operatorId, id, role, status);
        return Result.success("操作成功");
    }

    @Operation(summary = "删除管理员")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable("id") Long id, HttpServletRequest request) {
        Long operatorId = AdminAuth.requireSuperAdmin(request);
        adminAuthService.deleteAdmin(operatorId, id);
        return Result.success("删除成功");
    }

    @Operation(summary = "重置密码")
    @PostMapping("/{id}/reset-password")
    public Result<?> resetPassword(
            @PathVariable("id") Long id,
            @RequestParam("newPassword") String newPassword,
            HttpServletRequest request) {
        AdminAuth.requireSuperAdmin(request);
        adminAuthService.resetPassword(id, newPassword);
        return Result.success("密码重置成功");
    }
}
