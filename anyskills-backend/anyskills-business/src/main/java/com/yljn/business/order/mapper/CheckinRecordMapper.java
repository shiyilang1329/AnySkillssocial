package com.yljn.business.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.order.domain.entity.CheckinRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 打卡记录Mapper
 * @author Kiro
 */
@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {
}
