package com.yljn.business.privilege.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.privilege.domain.entity.SignRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签到记录Mapper
 * @author Kiro
 */
@Mapper
public interface SignRecordMapper extends BaseMapper<SignRecord> {
}
