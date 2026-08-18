package com.yljn.business.banner.controller;

import com.yljn.business.banner.domain.entity.Banner;
import com.yljn.business.banner.service.IBannerService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Banner", description = "首页轮播图")
@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private IBannerService bannerService;

    @Operation(summary = "启用Banner列表", description = "获取启用状态的首页轮播图")
    @GetMapping("/list")
    public Result<List<Banner>> getEnabledBanners() {
        return Result.success(bannerService.getEnabledBanners());
    }
}
