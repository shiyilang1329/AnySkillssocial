package com.yljn.business.service.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.service.IOrderService;
import com.yljn.business.service.domain.dto.ServicePublishDTO;
import com.yljn.business.service.domain.dto.ServiceStatusDTO;
import com.yljn.business.service.domain.vo.ServiceContactVO;
import com.yljn.business.service.domain.vo.ServiceVO;
import com.yljn.business.service.service.IServiceService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 服务广场Controller。
 */
@Tag(name = "服务广场", description = "服务发布、列表、详情")
@RestController
@RequestMapping("/api/service")
public class ServiceController {

    @Autowired
    private IServiceService serviceService;

    @Autowired
    private IOrderService orderService;

    @Operation(summary = "发布服务")
    @PostMapping("/publish")
    public Result<Long> publishService(
            @Validated @RequestBody ServicePublishDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Long serviceId = serviceService.publishService(userId, dto);
        return Result.success("发布成功", serviceId);
    }

    @Operation(summary = "服务广场列表")
    @GetMapping("/list")
    public Result<Page<ServiceVO>> getServiceList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "分区:0普通 1官方认证 2名人服务") @RequestParam(value = "level", required = false) Integer level,
            @Parameter(description = "类别ID") @RequestParam(value = "categoryId", required = false) Long categoryId,
            @Parameter(description = "标题/内容/标签关键词") @RequestParam(value = "keyword", required = false) String keyword,
            @Parameter(description = "最低价") @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @Parameter(description = "最高价") @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(serviceService.getServiceList(userId, page, size, level, categoryId, keyword, minPrice, maxPrice));
    }

    @Operation(summary = "服务详情")
    @GetMapping("/{id}")
    public Result<ServiceVO> getServiceDetail(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(serviceService.getServiceDetail(userId, id));
    }

    @Operation(summary = "解锁服务联系方式")
    @PostMapping("/{id}/unlock-contact")
    public Result<ServiceContactVO> unlockServiceContact(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(serviceService.unlockServiceContact(userId, id));
    }

    @Operation(summary = "我的服务详情", description = "发布者查看自己的服务，包含已下架服务")
    @GetMapping("/my/{id}")
    public Result<ServiceVO> getMyServiceDetail(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(serviceService.getMyServiceDetail(userId, id));
    }

    @Operation(summary = "购买服务", description = "根据服务创建待打卡订单")
    @PostMapping("/{id}/order")
    public Result<Long> createServiceOrder(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = orderService.createServiceOrder(id, userId);
        return Result.success("下单成功", orderId);
    }

    @Operation(summary = "我发布的服务")
    @GetMapping("/my/published")
    public Result<Page<ServiceVO>> getMyServices(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:null全部 0下架 1上架") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(serviceService.getMyServices(userId, page, size, status));
    }

    @Operation(summary = "编辑我的服务")
    @PutMapping("/{id}")
    public Result<Void> updateMyService(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            @Validated @RequestBody ServicePublishDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        serviceService.updateMyService(userId, id, dto);
        return Result.success();
    }

    @Operation(summary = "更新我的服务状态", description = "发布者上架或下架自己的服务")
    @PostMapping("/{id}/status")
    public Result<Void> updateMyServiceStatus(
            @Parameter(description = "服务ID") @PathVariable("id") Long id,
            @Validated @RequestBody ServiceStatusDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        serviceService.updateMyServiceStatus(userId, id, dto.getStatus());
        return Result.success();
    }
}
