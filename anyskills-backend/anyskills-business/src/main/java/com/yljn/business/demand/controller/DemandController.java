package com.yljn.business.demand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.domain.Result;
import com.yljn.business.demand.domain.dto.DemandPublishDTO;
import com.yljn.business.demand.domain.vo.DemandVO;
import com.yljn.business.demand.service.IDemandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * 需求Controller
 * @author Kiro
 */
@Tag(name = "需求管理", description = "需求发布、抢单大厅、需求详情")
@RestController
@RequestMapping("/api/demand")
public class DemandController {

    @Autowired
    private IDemandService demandService;

    /**
     * 发布需求
     */
    @Operation(summary = "发布需求", description = "用户发布新需求，消耗发布权益")
    @PostMapping("/publish")
    public Result<Long> publishDemand(
            @Validated @RequestBody DemandPublishDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Long demandId = demandService.publishDemand(userId, dto);
        return Result.success("发布成功", demandId);
    }

    /**
     * 抢单大厅列表
     */
    @Operation(summary = "抢单大厅", description = "获取需求列表，支持筛选")
    @GetMapping("/list")
    public Result<Page<DemandVO>> getDemandList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "是否有面试福利:null全部 1有 0无") @RequestParam(value = "hasInterview", required = false) Integer hasInterview,
            @Parameter(description = "类别ID") @RequestParam(value = "categoryId", required = false) Long categoryId,
            @Parameter(description = "排序:1最新 2金额从高到低 3距离最近") @RequestParam(value = "orderBy", defaultValue = "1") Integer orderBy,
            @Parameter(description = "标题/内容/标签关键词") @RequestParam(value = "keyword", required = false) String keyword,
            @Parameter(description = "当前位置经度") @RequestParam(value = "longitude", required = false) BigDecimal longitude,
            @Parameter(description = "当前位置纬度") @RequestParam(value = "latitude", required = false) BigDecimal latitude,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<DemandVO> result = demandService.getDemandList(userId, page, size, hasInterview, categoryId, orderBy, longitude, latitude, keyword);
        return Result.success(result);
    }

    /**
     * 需求详情
     */
    @Operation(summary = "需求详情", description = "查看需求详细信息")
    @GetMapping("/{id}")
    public Result<DemandVO> getDemandDetail(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        DemandVO detail = demandService.getDemandDetail(userId, id);
        return Result.success(detail);
    }

    /**
     * 我发布的需求列表
     */
    @Operation(summary = "我发布的需求", description = "查看我发布的需求列表")
    @GetMapping("/my/published")
    public Result<Page<DemandVO>> getMyDemands(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:null全部") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<DemandVO> result = demandService.getMyDemands(userId, page, size, status);
        return Result.success(result);
    }

    /**
     * 我收藏的需求列表
     */
    @Operation(summary = "我收藏的需求", description = "查看我收藏的需求列表")
    @GetMapping("/my/favorites")
    public Result<Page<DemandVO>> getMyFavorites(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<DemandVO> result = demandService.getMyFavorites(userId, page, size);
        return Result.success(result);
    }

    /**
     * 我发布的需求详情
     */
    @Operation(summary = "我发布的需求详情", description = "编辑前查看我发布的需求详情")
    @GetMapping("/my/{id}")
    public Result<DemandVO> getMyDemandDetail(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        DemandVO detail = demandService.getMyDemandDetail(userId, id);
        return Result.success(detail);
    }

    /**
     * 更新我发布的需求
     */
    @Operation(summary = "更新我发布的需求", description = "仅招募中且无人报名的需求可编辑")
    @PutMapping("/{id}")
    public Result<?> updateDemand(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            @Validated @RequestBody DemandPublishDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        demandService.updateDemand(userId, id, dto);
        return Result.success("更新成功");
    }

    /**
     * 取消需求
     */
    @Operation(summary = "取消需求", description = "取消已发布的需求，触发违约处理")
    @PostMapping("/{id}/cancel")
    public Result<?> cancelDemand(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            @Parameter(description = "取消原因") @RequestParam("reason") String reason,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        demandService.cancelDemand(userId, id, reason);
        return Result.success("需求已取消");
    }

    /**
     * 删除需求
     */
    @Operation(summary = "删除需求", description = "删除我发布的已下架、已完成或已取消需求")
    @DeleteMapping("/{id}")
    public Result<?> deleteDemand(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        demandService.deleteDemand(userId, id);
        return Result.success("删除成功");
    }

    /**
     * 收藏需求
     */
    @Operation(summary = "收藏需求", description = "收藏需求到我的收藏")
    @PostMapping("/{id}/favorite")
    public Result<?> favoriteDemand(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        demandService.favoriteDemand(userId, id);
        return Result.success("收藏成功");
    }

    /**
     * 取消收藏需求
     */
    @Operation(summary = "取消收藏需求", description = "从我的收藏移除需求")
    @DeleteMapping("/{id}/favorite")
    public Result<?> unfavoriteDemand(
            @Parameter(description = "需求ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        demandService.unfavoriteDemand(userId, id);
        return Result.success("已取消收藏");
    }
}
