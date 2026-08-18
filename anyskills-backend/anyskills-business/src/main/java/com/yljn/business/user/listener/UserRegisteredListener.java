package com.yljn.business.user.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.payment.domain.entity.Account;
import com.yljn.business.payment.mapper.AccountMapper;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.system.event.UserRegisteredEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 新用户注册后的业务初始化。
 */
@Slf4j
@Component
public class UserRegisteredListener {

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @EventListener
    @Transactional(rollbackFor = Exception.class)
    public void onUserRegistered(UserRegisteredEvent event) {
        Long userId = event.getUserId();
        initAccount(userId);
        initRights(userId);
        log.info("新用户业务初始化完成: userId={}", userId);
    }

    private void initAccount(Long userId) {
        Long count = accountMapper.selectCount(new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId));
        if (count > 0) {
            return;
        }

        Account account = new Account();
        account.setUserId(userId);
        account.setCashBalance(BigDecimal.ZERO);
        account.setFrozenAmount(BigDecimal.ZERO);
        account.setPointBalance(BigDecimal.ZERO);
        account.setTotalIncome(BigDecimal.ZERO);
        account.setTotalExpense(BigDecimal.ZERO);
        accountMapper.insert(account);
    }

    private void initRights(Long userId) {
        Long count = userRightsMapper.selectCount(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));
        if (count > 0) {
            return;
        }

        UserRights rights = new UserRights();
        rights.setUserId(userId);
        rights.setPublishCount(0);
        rights.setBrowseCount(0);
        rights.setUnlockCount(0);
        rights.setGeneralCount(0);
        rights.setTopCount(0);
        userRightsMapper.insert(rights);
    }
}
