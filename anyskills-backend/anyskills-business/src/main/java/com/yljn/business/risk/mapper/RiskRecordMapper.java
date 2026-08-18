package com.yljn.business.risk.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.risk.domain.entity.RiskRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 风控记录 Mapper
 */
@Mapper
public interface RiskRecordMapper extends BaseMapper<RiskRecord> {
}
