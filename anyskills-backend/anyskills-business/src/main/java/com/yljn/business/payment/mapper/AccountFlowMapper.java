package com.yljn.business.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.payment.domain.entity.AccountFlow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 账户流水Mapper
 * @author Kiro
 */
@Mapper
public interface AccountFlowMapper extends BaseMapper<AccountFlow> {
}
