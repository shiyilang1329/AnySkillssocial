package com.yljn.business.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.order.domain.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单Mapper
 * @author Kiro
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
