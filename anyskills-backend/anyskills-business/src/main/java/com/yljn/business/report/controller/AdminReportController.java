package com.yljn.business.report.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.report.domain.dto.AdminReportAuditDTO;
import com.yljn.business.report.domain.vo.ReportVO;
import com.yljn.business.report.service.IReportService;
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
 * 管理端举报/申诉。
 */
@Tag(name = "管理端-举报申诉", description = "申诉查询、审核")
@RestController
@RequestMapping("/api/admin/report")
public class AdminReportController {

    @Autowired
    private IReportService reportService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "申诉列表")
    @GetMapping("/list")
    public Result<Page<ReportVO>> getReports(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待处理 1成立 2不成立") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "目标类型:3订单") @RequestParam(value = "targetType", required = false) Integer targetType,
            @Parameter(description = "相关用户ID") @RequestParam(value = "userId", required = false) Long userId,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(reportService.getAdminReports(page, size, status, targetType, userId));
    }

    @Operation(summary = "申诉详情")
    @GetMapping("/{id}")
    public Result<ReportVO> getReportDetail(@PathVariable("id") Long id, HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(reportService.getAdminReportDetail(id));
    }

    @Operation(summary = "审核申诉")
    @PostMapping("/{id}/audit")
    public Result<?> auditReport(
            @PathVariable("id") Long id,
            @Valid @RequestBody AdminReportAuditDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        reportService.auditReport(id, dto);
        operationLogService.record(adminId, "举报/申诉审核", dto.getStatus() == 1 ? "判定成立" : "判定不成立", "report", id, dto.getAuditRemark());
        return Result.success("处理成功");
    }

    private Long requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        return userId;
    }
}
