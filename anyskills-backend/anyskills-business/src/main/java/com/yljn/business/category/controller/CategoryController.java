package com.yljn.business.category.controller;

import com.yljn.business.category.domain.entity.Category;
import com.yljn.business.category.service.ICategoryService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 类别Controller。
 */
@Tag(name = "类别管理", description = "需求/服务类别查询")
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private ICategoryService categoryService;

    @Operation(summary = "类别列表", description = "获取启用类别，type=1需求，type=2服务，type=3通用")
    @GetMapping("/list")
    public Result<List<Category>> getCategoryList(
            @Parameter(description = "类型:1需求 2服务 3通用") @RequestParam(value = "type", required = false) Integer type
    ) {
        return Result.success(categoryService.getEnabledCategories(type));
    }
}
