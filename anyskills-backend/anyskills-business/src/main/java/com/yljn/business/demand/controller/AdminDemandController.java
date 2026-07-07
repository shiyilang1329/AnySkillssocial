package com.yljn.business.demand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.demand.domain.dto.AdminDemandStatusDTO;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.service.IAdminDemandService;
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
 * 管理端需求Controller。
 */
@Tag(name = "管理端-需求管理", description = "需求查询、下架、恢复")
@RestController
@RequestMapping("/api/admin/demand")
public class AdminDemandController {

    @Autowired
    private IAdminDemandService adminDemandService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "需求列表")
    @GetMapping("/list")
    public Result<Page<Demand>> getDemandList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0下架 1招募中 2满员 3完成 4取消") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "发布用户ID") @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "标题/编号/内容关键词") @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminDemandService.getDemandList(page, size, status, userId, keyword));
    }

    @Operation(summary = "需求详情")
    @GetMapping("/{id}")
    public Result<Demand> getDemandDetail(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminDemandService.getDemandDetail(id));
    }

    @Operation(summary = "更新需求状态", description = "status:0下架 1恢复招募")
    @PostMapping("/{id}/status")
    public Result<?> updateDemandStatus(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            @Valid @RequestBody AdminDemandStatusDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminDemandService.updateDemandStatus(id, dto);
        operationLogService.record(adminId, "需求管理", dto.getStatus() == 0 ? "下架需求" : "恢复需求", "demand", id, "status=" + dto.getStatus());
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
