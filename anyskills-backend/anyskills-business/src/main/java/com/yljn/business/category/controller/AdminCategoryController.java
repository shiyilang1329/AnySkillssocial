package com.yljn.business.category.controller;

import com.yljn.business.category.domain.dto.CategoryDTO;
import com.yljn.business.category.domain.entity.Category;
import com.yljn.business.category.service.IAdminCategoryService;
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

import java.util.List;

/**
 * 管理端类别Controller。
 */
@Tag(name = "管理端-类别管理", description = "类别CRUD")
@RestController
@RequestMapping("/api/admin/category")
public class AdminCategoryController {

    @Autowired
    private IAdminCategoryService adminCategoryService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "类别列表")
    @GetMapping("/list")
    public Result<List<Category>> getCategoryList(
            @Parameter(description = "类型:1需求 2服务 3通用") @RequestParam(value = "type", required = false) Integer type,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(adminCategoryService.getCategoryList(type));
    }

    @Operation(summary = "新增类别")
    @PostMapping
    public Result<Category> createCategory(
            @Valid @RequestBody CategoryDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        Category category = adminCategoryService.createCategory(dto);
        operationLogService.record(adminId, "类别管理", "新增类别", "category", category.getId(), category.getName());
        return Result.success(category);
    }

    @Operation(summary = "编辑类别")
    @PutMapping("/{id}")
    public Result<Category> updateCategory(
            @Parameter(description = "类别ID") @PathVariable("id") Long id,
            @Valid @RequestBody CategoryDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        Category category = adminCategoryService.updateCategory(id, dto);
        operationLogService.record(adminId, "类别管理", "编辑类别", "category", id, category.getName());
        return Result.success(category);
    }

    @Operation(summary = "删除类别")
    @DeleteMapping("/{id}")
    public Result<?> deleteCategory(
            @Parameter(description = "类别ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long adminId = requireAdmin(request);
        adminCategoryService.deleteCategory(id);
        operationLogService.record(adminId, "类别管理", "删除类别", "category", id, "删除类别");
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
