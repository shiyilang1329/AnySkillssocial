package com.yljn.business.stats.controller;

import com.yljn.business.stats.domain.vo.DashboardVO;
import com.yljn.business.stats.service.IAdminStatsService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端数据统计Controller。
 */
@Tag(name = "管理端-数据统计", description = "Dashboard概览与趋势")
@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private IAdminStatsService adminStatsService;

    @Operation(summary = "Dashboard概览数据")
    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(adminStatsService.getDashboard());
    }

    @Operation(summary = "趋势数据")
    @GetMapping("/trend")
    public Result<DashboardVO> getTrend(
            @Parameter(description = "天数,默认7天") @RequestParam(value = "days", defaultValue = "7") Integer days,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminStatsService.getTrend(days));
    }

    private void requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
    }
}
