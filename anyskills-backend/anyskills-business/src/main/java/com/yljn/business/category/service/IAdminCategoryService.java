package com.yljn.business.category.service;

import com.yljn.business.category.domain.dto.CategoryDTO;
import com.yljn.business.category.domain.entity.Category;

import java.util.List;

/**
 * 管理端类别管理服务。
 */
public interface IAdminCategoryService {

    List<Category> getCategoryList(Integer type);

    Category createCategory(CategoryDTO dto);

    Category updateCategory(Long id, CategoryDTO dto);

    void deleteCategory(Long id);
}
