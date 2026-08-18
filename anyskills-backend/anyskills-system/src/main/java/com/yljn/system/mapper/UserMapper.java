package com.yljn.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.system.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 * @author Kiro
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    // MyBatis-Plus已提供基础CRUD，无需额外定义
    // 如需复杂查询可在此添加自定义方法
}
