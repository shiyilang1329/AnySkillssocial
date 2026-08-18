package com.yljn.business.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.category.domain.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 类别Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
