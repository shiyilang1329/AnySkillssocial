package com.yljn.business.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.dto.WithdrawAuditDTO;
import com.yljn.business.payment.domain.entity.Account;
import com.yljn.business.payment.domain.entity.AccountFlow;
import com.yljn.business.payment.domain.entity.Withdraw;
import com.yljn.business.payment.mapper.AccountFlowMapper;
import com.yljn.business.payment.mapper.AccountMapper;
import com.yljn.business.payment.mapper.WithdrawMapper;
import com.yljn.business.payment.service.IAdminWithdrawService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端提现服务实现。
 */
@Service
public class AdminWithdrawServiceImpl implements IAdminWithdrawService {

    @Autowired
    private WithdrawMapper withdrawMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private AccountFlowMapper accountFlowMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Page<Withdraw> getWithdrawList(Integer page, Integer size, Integer status, Integer accountType, Long userId) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 100);
        validateWithdrawStatus(status);
        validateAccountType(accountType);
        Page<Withdraw> withdrawPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Withdraw> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Withdraw::getStatus, status);
        }
        if (accountType != null) {
            wrapper.eq(Withdraw::getAccountType, accountType);
        }
        if (userId != null) {
            wrapper.eq(Withdraw::getUserId, userId);
        }

        wrapper.orderByAsc(Withdraw::getStatus)
                .orderByDesc(Withdraw::getCreateTime);
        Page<Withdraw> result = withdrawMapper.selectPage(withdrawPage, wrapper);
        fillUserNicknames(result.getRecords());
        return result;
    }

    private void fillUserNicknames(List<Withdraw> withdraws) {
        if (withdraws == null || withdraws.isEmpty()) return;
        List<Long> userIds = withdraws.stream()
                .map(Withdraw::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) return;
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> nicknameMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getPhone() != null ? u.getPhone() : "用户" + u.getId()));
        for (Withdraw w : withdraws) {
            w.setUserNickname(nicknameMap.getOrDefault(w.getUserId(), "用户" + w.getUserId()));
        }
    }

    @Override
    public Withdraw getWithdrawDetail(Long id) {
        Withdraw withdraw = withdrawMapper.selectById(id);
        if (withdraw == null) {
            throw new BizException("提现申请不存在");
        }
        return withdraw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditWithdraw(Long id, WithdrawAuditDTO dto) {
        Withdraw withdraw = getWithdrawDetail(id);
        Integer action = dto.getAction();

        if (action == 1) {
            approve(withdraw);
        } else if (action == 2) {
            complete(withdraw);
        } else if (action == 3) {
            rejectAndRefund(withdraw);
        } else {
            throw new BizException("审核动作参数错误");
        }
    }

    private void approve(Withdraw withdraw) {
        if (withdraw.getStatus() == null || withdraw.getStatus() != 0) {
            throw new BizException("只有待审提现可审核通过");
        }
        withdraw.setStatus(1);
        updateWithdraw(withdraw);
    }

    private void complete(Withdraw withdraw) {
        if (withdraw.getStatus() == null || withdraw.getStatus() != 1) {
            throw new BizException("只有已通过提现可标记完成");
        }
        withdraw.setStatus(2);
        updateWithdraw(withdraw);
    }

    private void rejectAndRefund(Withdraw withdraw) {
        if (withdraw.getStatus() == null || withdraw.getStatus() == 2 || withdraw.getStatus() == 3) {
            throw new BizException("该提现申请不可驳回");
        }

        Account account = accountMapper.selectOne(new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, withdraw.getUserId()));
        if (account == null) {
            throw new BizException("用户账户不存在");
        }

        BigDecimal amount = safeAmount(withdraw.getAmount());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("提现金额异常");
        }
        if (withdraw.getAccountType() != null && withdraw.getAccountType() == 1) {
            account.setCashBalance(safeAmount(account.getCashBalance()).add(amount));
        } else if (withdraw.getAccountType() != null && withdraw.getAccountType() == 2) {
            account.setPointBalance(safeAmount(account.getPointBalance()).add(amount));
        } else {
            throw new BizException("账户类型错误");
        }

        BigDecimal totalExpense = safeAmount(account.getTotalExpense()).subtract(amount);
        account.setTotalExpense(totalExpense.max(BigDecimal.ZERO));

        int accountRows = accountMapper.updateById(account);
        if (accountRows == 0) {
            throw new BizException("账户退款失败，请重试");
        }

        withdraw.setStatus(3);
        updateWithdraw(withdraw);

        BigDecimal balance = withdraw.getAccountType() == 1
                ? account.getCashBalance()
                : account.getPointBalance();
        saveFlow(withdraw.getUserId(), withdraw.getAccountType(), amount, balance, withdraw.getId());
    }

    private void updateWithdraw(Withdraw withdraw) {
        int rows = withdrawMapper.updateById(withdraw);
        if (rows == 0) {
            throw new BizException("提现申请更新失败，请重试");
        }
    }

    private void saveFlow(Long userId, Integer accountType, BigDecimal amount, BigDecimal balance, Long refId) {
        AccountFlow flow = new AccountFlow();
        flow.setFlowNo("F" + IdUtil.getSnowflakeNextIdStr());
        flow.setUserId(userId);
        flow.setAccountType(accountType);
        flow.setFlowType(1);
        flow.setAmount(amount);
        flow.setBalance(balance);
        flow.setBizType("refund");
        flow.setRefId(refId);
        flow.setRemark("提现驳回退款");
        accountFlowMapper.insert(flow);
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size, int maxSize) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, maxSize);
    }

    private void validateWithdrawStatus(Integer status) {
        if (status != null && status != 0 && status != 1 && status != 2 && status != 3) {
            throw new BizException("提现状态错误");
        }
    }

    private void validateAccountType(Integer accountType) {
        if (accountType != null && accountType != 1 && accountType != 2) {
            throw new BizException("账户类型错误");
        }
    }
}
