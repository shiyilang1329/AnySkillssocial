package com.yljn.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.AdminOperationLog;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端操作日志Controller。
 */
@Tag(name = "管理端-操作日志", description = "管理端高风险操作审计")
@RestController
@RequestMapping("/api/admin/operation-log")
public class AdminOperationLogController {

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "操作日志列表")
    @GetMapping("/list")
    public Result<Page<AdminOperationLog>> getLogList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "模块") @RequestParam(value = "module", required = false) String module,
            @Parameter(description = "动作") @RequestParam(value = "action", required = false) String action,
            @Parameter(description = "管理员ID") @RequestParam(value = "adminId", required = false) Long adminId,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(operationLogService.getLogList(page, size, module, action, adminId));
    }

    private void requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
    }
}
