package com.yljn.business.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.message.domain.entity.Message;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息Mapper。
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}
