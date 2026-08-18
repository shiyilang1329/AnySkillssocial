package com.yljn.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.system.domain.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端管理员 Mapper。
 */
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUser> {
}
