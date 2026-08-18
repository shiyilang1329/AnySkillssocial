package com.yljn.business.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.payment.domain.entity.Account;
import org.apache.ibatis.annotations.Mapper;

/**
 * 账户Mapper
 * @author Kiro
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {
}
