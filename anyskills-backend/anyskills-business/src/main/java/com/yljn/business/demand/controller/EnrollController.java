package com.yljn.business.demand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.business.demand.domain.dto.EnrollDTO;
import com.yljn.business.demand.domain.vo.EnrollVO;
import com.yljn.business.demand.service.IEnrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 报名Controller
 * @author Kiro
 */
@Tag(name = "需求报名", description = "报名需求、审核报名、报名列表")
@RestController
@RequestMapping("/api/enroll")
public class EnrollController {

    @Autowired
    private IEnrollService enrollService;

    /**
     * 报名需求
     */
    @Operation(summary = "报名需求", description = "用户报名需求，提交视频")
    @PostMapping("/apply")
    public Result<?> applyEnroll(
            @Validated @RequestBody EnrollDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        enrollService.applyEnroll(userId, dto);
        return Result.success("报名成功");
    }

    /**
     * 获取需求的报名列表（需求发布者查看）
     */
    @Operation(summary = "需求的报名列表", description = "需求发布者查看报名列表")
    @GetMapping("/demand/{demandId}")
    public Result<Page<EnrollVO>> getDemandEnrollList(
            @Parameter(description = "需求ID") @PathVariable("demandId") Long demandId,
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:null全部") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<EnrollVO> result = enrollService.getDemandEnrollList(userId, demandId, page, size, status);
        return Result.success(result);
    }

    /**
     * 审核报名（通过/拒绝）
     */
    @Operation(summary = "审核报名", description = "需求发布者审核报名")
    @PostMapping("/{enrollId}/audit")
    public Result<?> auditEnroll(
            @Parameter(description = "报名ID") @PathVariable("enrollId") Long enrollId,
            @Parameter(description = "审核结果:1通过 2拒绝") @RequestParam("auditResult") Integer auditResult,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        enrollService.auditEnroll(userId, enrollId, auditResult);
        return Result.success("审核成功");
    }

    /**
     * 解锁报名者联系方式
     */
    @Operation(summary = "解锁报名联系方式", description = "需求发布者解锁已通过报名者联系方式，首位免费，第二位起消耗解锁权益")
    @PostMapping("/{enrollId}/unlock-contact")
    public Result<EnrollVO> unlockEnrollContact(
            @Parameter(description = "报名ID") @PathVariable("enrollId") Long enrollId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        EnrollVO result = enrollService.unlockEnrollContact(userId, enrollId);
        return Result.success("解锁成功", result);
    }

    /**
     * 我的报名列表（服务方查看）
     */
    @Operation(summary = "我的报名列表", description = "查看我报名的需求列表")
    @GetMapping("/my/list")
    public Result<Page<EnrollVO>> getMyEnrollList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:null全部") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<EnrollVO> result = enrollService.getMyEnrollList(userId, page, size, status);
        return Result.success(result);
    }

    /**
     * 取消报名
     */
    @Operation(summary = "取消报名", description = "取消报名")
    @PostMapping("/{enrollId}/cancel")
    public Result<?> cancelEnroll(
            @Parameter(description = "报名ID") @PathVariable("enrollId") Long enrollId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        enrollService.cancelEnroll(userId, enrollId);
        return Result.success("已取消报名");
    }
}
