package com.yljn.business.report.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.report.domain.dto.OrderAppealDTO;
import com.yljn.business.report.domain.dto.UserReportDTO;
import com.yljn.business.report.domain.vo.ReportVO;
import com.yljn.business.report.service.IReportService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 举报/申诉。
 */
@Tag(name = "举报申诉", description = "订单申诉、我的申诉记录")
@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private IReportService reportService;

    @Operation(summary = "提交订单申诉")
    @PostMapping("/order-appeal")
    public Result<Long> submitOrderAppeal(@Valid @RequestBody OrderAppealDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("申诉已提交", reportService.submitOrderAppeal(userId, dto));
    }

    @Operation(summary = "提交用户举报")
    @PostMapping("/user")
    public Result<Long> submitUserReport(@Valid @RequestBody UserReportDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("举报已提交", reportService.submitUserReport(userId, dto));
    }

    @Operation(summary = "我的申诉记录")
    @GetMapping("/my/list")
    public Result<Page<ReportVO>> getMyReports(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待处理 1成立 2不成立") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(reportService.getMyReports(userId, page, size, status));
    }
}
