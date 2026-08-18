package com.yljn.business.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.chat.domain.entity.PrivateMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrivateMessageMapper extends BaseMapper<PrivateMessage> {
}
