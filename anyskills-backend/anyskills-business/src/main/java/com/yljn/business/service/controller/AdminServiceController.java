package com.yljn.business.service.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.service.domain.dto.ServiceStatusDTO;
import com.yljn.business.service.domain.dto.ServiceLevelDTO;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.service.IAdminServiceService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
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
 * 管理端服务Controller。
 */
@Tag(name = "管理端-服务管理", description = "服务查询、上下架")
@RestController
@RequestMapping("/api/admin/service")
public class AdminServiceController {

    @Autowired
    private IAdminServiceService adminServiceService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "服务列表")
    @GetMapping("/list")
    public Result<Page<SkillService>> getServiceList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0下架 1上架") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "发布用户ID") @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "标题/编号/内容关键词") @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminServiceService.getServiceList(page, size, status, userId, keyword));
    }

    @Operation(summary = "服务详情")
    @GetMapping("/{id}")
    public Result<SkillService> getServiceDetail(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminServiceService.getServiceDetail(id));
    }

    @Operation(summary = "更新服务状态", description = "status:0下架 1上架")
    @PostMapping("/{id}/status")
    public Result<?> updateServiceStatus(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            @Valid @RequestBody ServiceStatusDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminServiceService.updateServiceStatus(id, dto.getStatus());
        operationLogService.record(adminId, "服务管理", dto.getStatus() == 0 ? "下架服务" : "上架服务", "service", id, "status=" + dto.getStatus());
        return Result.success("操作成功");
    }

    @Operation(summary = "设置服务分区", description = "level:0普通 1官方认证 2名人服务")
    @PostMapping("/{id}/level")
    public Result<?> updateServiceLevel(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            @Valid @RequestBody ServiceLevelDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminServiceService.updateServiceLevel(id, dto.getLevel());
        operationLogService.record(adminId, "服务管理", "设置服务分区", "service", id, "level=" + dto.getLevel());
        return Result.success("操作成功");
    }

    private Long requireAdmin(HttpServletRequest request) {
        return AdminAuth.requireAdmin(request);
    }
}
