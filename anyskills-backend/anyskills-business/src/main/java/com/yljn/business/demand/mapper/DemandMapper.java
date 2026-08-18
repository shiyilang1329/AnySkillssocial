package com.yljn.business.demand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.demand.domain.entity.Demand;
import org.apache.ibatis.annotations.Mapper;

/**
 * 需求Mapper
 * @author Kiro
 */
@Mapper
public interface DemandMapper extends BaseMapper<Demand> {
}
