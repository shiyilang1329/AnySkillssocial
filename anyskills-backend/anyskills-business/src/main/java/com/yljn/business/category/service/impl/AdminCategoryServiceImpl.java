package com.yljn.business.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.category.domain.dto.CategoryDTO;
import com.yljn.business.category.domain.entity.Category;
import com.yljn.business.category.mapper.CategoryMapper;
import com.yljn.business.category.service.IAdminCategoryService;
import com.yljn.common.core.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端类别管理服务实现。
 */
@Service
public class AdminCategoryServiceImpl implements IAdminCategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> getCategoryList(Integer type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Category::getType, type);
        }
        wrapper.orderByAsc(Category::getSort, Category::getId);
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public Category createCategory(CategoryDTO dto) {
        validateType(dto.getType());

        Category category = new Category();
        category.setName(dto.getName().trim());
        category.setType(dto.getType());
        category.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        category.setIcon(dto.getIcon());
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        category.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        category.setCreateTime(LocalDateTime.now());

        categoryMapper.insert(category);
        return category;
    }

    @Override
    public Category updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("类别不存在");
        }
        validateType(dto.getType());

        category.setName(dto.getName().trim());
        category.setType(dto.getType());
        if (dto.getParentId() != null) {
            category.setParentId(dto.getParentId());
        }
        if (dto.getIcon() != null) {
            category.setIcon(dto.getIcon());
        }
        if (dto.getSort() != null) {
            category.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            category.setStatus(dto.getStatus());
        }

        categoryMapper.updateById(category);
        return category;
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("类别不存在");
        }
        categoryMapper.deleteById(id);
    }

    private void validateType(Integer type) {
        if (type == null || (type != 1 && type != 2 && type != 3)) {
            throw new BizException("类别类型参数错误：1需求 2服务 3通用");
        }
    }
}
