package com.yljn.business.evaluation.controller;

import com.yljn.common.core.domain.Result;
import com.yljn.business.evaluation.domain.dto.EvaluationDTO;
import com.yljn.business.evaluation.service.IEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 评价Controller
 * @author Kiro
 */
@Tag(name = "评价管理", description = "订单评价")
@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired
    private IEvaluationService evaluationService;

    @Operation(summary = "提交评价", description = "订单完成后双方互评")
    @PostMapping("/submit")
    public Result<?> submitEvaluation(
            @Validated @RequestBody EvaluationDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        evaluationService.submitEvaluation(userId, dto);
        return Result.success("评价成功");
    }
}
