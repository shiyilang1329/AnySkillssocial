package com.yljn.business.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.payment.domain.entity.Withdraw;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提现申请Mapper。
 */
@Mapper
public interface WithdrawMapper extends BaseMapper<Withdraw> {
}
