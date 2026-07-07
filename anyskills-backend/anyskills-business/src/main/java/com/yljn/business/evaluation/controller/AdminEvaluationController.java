package com.yljn.business.evaluation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.evaluation.domain.entity.Evaluation;
import com.yljn.business.evaluation.service.IAdminEvaluationService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端评价Controller。
 */
@Tag(name = "管理端-评价管理", description = "评价查询、删除")
@RestController
@RequestMapping("/api/admin/evaluation")
public class AdminEvaluationController {

    @Autowired
    private IAdminEvaluationService adminEvaluationService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "评价列表")
    @GetMapping("/list")
    public Result<Page<Evaluation>> getEvaluationList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "订单ID") @RequestParam(value = "orderId", required = false) Long orderId,
            @Parameter(description = "相关用户ID") @RequestParam(value = "userId", required = false) Long userId,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminEvaluationService.getEvaluationList(page, size, orderId, userId));
    }

    @Operation(summary = "删除评价")
    @DeleteMapping("/{id}")
    public Result<?> deleteEvaluation(
            @Parameter(description = "评价ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminEvaluationService.deleteEvaluation(id);
        operationLogService.record(adminId, "评价管理", "删除评价", "evaluation", id, "删除违规评价");
        return Result.success("删除成功");
    }

    private Long requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        return userId;
    }
}
