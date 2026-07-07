package com.yljn.business.moment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.moment.domain.dto.AdminMomentStatusDTO;
import com.yljn.business.moment.domain.vo.MomentVO;
import com.yljn.business.moment.service.IMomentService;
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
 * 管理端动态Controller。
 */
@Tag(name = "管理端-动态管理", description = "动态查询、隐藏、恢复")
@RestController
@RequestMapping("/api/admin/moment")
public class AdminMomentController {

    @Autowired
    private IMomentService momentService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "动态列表")
    @GetMapping("/list")
    public Result<Page<MomentVO>> getMomentList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0隐藏 1显示") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "发布用户ID") @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "内容关键词") @RequestParam(value = "keyword", required = false) String keyword,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(momentService.getAdminList(page, size, status, userId, keyword));
    }

    @Operation(summary = "动态详情")
    @GetMapping("/{id}")
    public Result<MomentVO> getMomentDetail(
            @Parameter(description = "动态ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(momentService.getAdminDetail(id));
    }

    @Operation(summary = "更新动态状态", description = "status:0隐藏 1恢复显示")
    @PostMapping("/{id}/status")
    public Result<?> updateMomentStatus(
            @Parameter(description = "动态ID") @PathVariable("id") Long id,
            @Valid @RequestBody AdminMomentStatusDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        momentService.updateAdminStatus(id, dto);
        operationLogService.record(adminId, "动态管理", dto.getStatus() == 0 ? "隐藏动态" : "恢复动态", "moment", id, "status=" + dto.getStatus());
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
