package com.yljn.business.banner.controller;

import com.yljn.business.banner.domain.entity.Banner;
import com.yljn.business.banner.service.IBannerService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端-Banner管理", description = "首页轮播图CRUD")
@RestController
@RequestMapping("/api/admin/banner")
public class AdminBannerController {

    @Autowired
    private IBannerService bannerService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "Banner列表（全部）")
    @GetMapping("/list")
    public Result<List<Banner>> getAllBanners(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(bannerService.getAllBanners());
    }

    @Operation(summary = "新增Banner")
    @PostMapping
    public Result<Banner> createBanner(@RequestBody Banner banner, HttpServletRequest request) {
        Long adminId = requireAdmin(request);
        Long id = bannerService.create(banner);
        banner.setId(id);
        operationLogService.record(adminId, "Banner管理", "新增Banner", "banner", id, banner.getTitle());
        return Result.success(banner);
    }

    @Operation(summary = "编辑Banner")
    @PutMapping("/{id}")
    public Result<?> updateBanner(
            @Parameter(description = "BannerID") @PathVariable("id") Long id,
            @RequestBody Banner banner,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        banner.setId(id);
        bannerService.update(banner);
        operationLogService.record(adminId, "Banner管理", "编辑Banner", "banner", id, banner.getTitle());
        return Result.success("更新成功");
    }

    @Operation(summary = "删除Banner")
    @DeleteMapping("/{id}")
    public Result<?> deleteBanner(
            @Parameter(description = "BannerID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        bannerService.delete(id);
        operationLogService.record(adminId, "Banner管理", "删除Banner", "banner", id, "删除Banner");
        return Result.success("删除成功");
    }

    @Operation(summary = "切换Banner状态")
    @PutMapping("/{id}/status")
    public Result<?> toggleStatus(
            @Parameter(description = "BannerID") @PathVariable("id") Long id,
            @RequestParam("status") Integer status,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        bannerService.toggleStatus(id, status);
        operationLogService.record(adminId, "Banner管理", "切换状态", "banner", id, "status=" + status);
        return Result.success("状态已更新");
    }

    private Long requireAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        return userId;
    }
}
