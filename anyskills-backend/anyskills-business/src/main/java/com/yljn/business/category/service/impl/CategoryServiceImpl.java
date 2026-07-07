package com.yljn.business.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.category.domain.entity.Category;
import com.yljn.business.category.mapper.CategoryMapper;
import com.yljn.business.category.service.ICategoryService;
import com.yljn.common.core.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 类别服务实现。
 */
@Service
public class CategoryServiceImpl implements ICategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> getEnabledCategories(Integer type) {
        if (type != null && type != 1 && type != 2 && type != 3) {
            throw new BizException("类别类型不正确");
        }
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        if (type != null) {
            wrapper.and(query -> query.eq(Category::getType, type).or().eq(Category::getType, 3));
        }
        wrapper.orderByAsc(Category::getSort)
                .orderByAsc(Category::getId);
        return categoryMapper.selectList(wrapper);
    }
}
