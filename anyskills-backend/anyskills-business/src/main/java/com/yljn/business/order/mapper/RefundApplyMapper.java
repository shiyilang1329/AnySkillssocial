package com.yljn.business.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.order.domain.entity.RefundApply;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退款申请 Mapper。
 */
@Mapper
public interface RefundApplyMapper extends BaseMapper<RefundApply> {
}
