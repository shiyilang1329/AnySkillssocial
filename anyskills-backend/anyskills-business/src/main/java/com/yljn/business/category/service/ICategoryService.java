package com.yljn.business.category.service;

import com.yljn.business.category.domain.entity.Category;

import java.util.List;

/**
 * 类别服务。
 */
public interface ICategoryService {

    /**
     * 获取启用类别列表。
     *
     * @param type 类型:1需求 2服务 3通用；为空返回全部启用类别
     * @return 类别列表
     */
    List<Category> getEnabledCategories(Integer type);
}
