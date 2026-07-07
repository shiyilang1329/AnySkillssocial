package com.yljn.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.system.domain.entity.UserAuth;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户认证信息Mapper。
 */
@Mapper
public interface UserAuthMapper extends BaseMapper<UserAuth> {
}
