package com.yljn.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.system.domain.entity.AdminOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端操作日志Mapper。
 */
@Mapper
public interface AdminOperationLogMapper extends BaseMapper<AdminOperationLog> {
}
