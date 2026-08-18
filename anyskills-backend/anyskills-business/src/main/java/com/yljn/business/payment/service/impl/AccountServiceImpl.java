package com.yljn.business.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.dto.WithdrawDTO;
import com.yljn.business.payment.domain.entity.Account;
import com.yljn.business.payment.domain.entity.AccountFlow;
import com.yljn.business.payment.domain.entity.Withdraw;
import com.yljn.business.payment.domain.vo.AccountVO;
import com.yljn.business.payment.mapper.AccountFlowMapper;
import com.yljn.business.payment.mapper.AccountMapper;
import com.yljn.business.payment.mapper.WithdrawMapper;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class AccountServiceImpl implements IAccountService {

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private AccountFlowMapper accountFlowMapper;

    @Autowired
    private WithdrawMapper withdrawMapper;

    @Value("${yljn.withdraw.max-pending-count:3}")
    private int maxPendingWithdrawCount;

    @Value("${yljn.withdraw.daily-count-limit:3}")
    private int dailyWithdrawCountLimit;

    @Value("${yljn.withdraw.daily-amount-limit:5000}")
    private BigDecimal dailyWithdrawAmountLimit;

    @Override
    public AccountVO getAccountInfo(Long userId) {
        Account account = getOrCreateAccount(userId);

        AccountVO vo = new AccountVO();
        BeanUtils.copyProperties(account, vo);

        // cashBalance 保存的是可用现金，frozenAmount 单独记录已冻结金额。
        vo.setAvailableBalance(safeAmount(account.getCashBalance()));

        return vo;
    }

    @Override
    public Page<AccountFlow> getFlowList(Long userId, Integer page, Integer size, Integer accountType, Integer flowType) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateAccountType(accountType);
        validateFlowType(flowType);
        Page<AccountFlow> flowPage = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<AccountFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountFlow::getUserId, userId);

        if (accountType != null) {
            wrapper.eq(AccountFlow::getAccountType, accountType);
        }
        if (flowType != null) {
            wrapper.eq(AccountFlow::getFlowType, flowType);
        }

        wrapper.orderByDesc(AccountFlow::getCreateTime);

        return accountFlowMapper.selectPage(flowPage, wrapper);
    }

    @Override
    public AccountFlow getFlowDetail(Long userId, Long flowId) {
        AccountFlow flow = accountFlowMapper.selectById(flowId);
        if (flow == null) {
            throw new BizException("流水记录不存在");
        }
        if (!flow.getUserId().equals(userId)) {
            throw new BizException("无权查看该流水");
        }
        return flow;
    }

    @Override
    public Page<Withdraw> getWithdrawList(Long userId, Integer page, Integer size, Integer status) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateWithdrawStatus(status);
        Page<Withdraw> withdrawPage = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<Withdraw> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdraw::getUserId, userId);
        if (status != null) {
            wrapper.eq(Withdraw::getStatus, status);
        }
        wrapper.orderByDesc(Withdraw::getCreateTime);

        return withdrawMapper.selectPage(withdrawPage, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("充值金额必须大于0");
        }

        Account account = getOrCreateAccount(userId);

        // 更新账户余额
        account.setCashBalance(account.getCashBalance().add(amount));
        account.setTotalIncome(account.getTotalIncome().add(amount));
        accountMapper.updateById(account);

        // 记录流水
        saveFlow(userId, 1, 1, amount, account.getCashBalance(), "recharge", null, "充值");

        log.info("充值成功: userId={}, amount={}", userId, amount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long withdraw(Long userId, WithdrawDTO dto) {
        BigDecimal amount = normalizeAmount(dto.getAmount());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("提现金额必须大于0");
        }

        Account account = getOrCreateAccount(userId);
        BigDecimal fee = BigDecimal.ZERO;
        BigDecimal actualAmount = amount;
        Integer accountType = dto.getAccountType();

        validateWithdrawRisk(userId, amount);

        if (accountType == 1) {
            if (safeAmount(account.getCashBalance()).compareTo(amount) < 0) {
                throw new BizException("现金可用余额不足");
            }
            account.setCashBalance(safeAmount(account.getCashBalance()).subtract(amount));
        } else if (accountType == 2) {
            if (amount.compareTo(new BigDecimal("100.00")) < 0) {
                throw new BizException("积分账户满100分可提现");
            }
            if (safeAmount(account.getPointBalance()).compareTo(amount) < 0) {
                throw new BizException("积分余额不足");
            }
            fee = amount.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
            actualAmount = amount.subtract(fee);
            account.setPointBalance(safeAmount(account.getPointBalance()).subtract(amount));
        } else {
            throw new BizException("账户类型错误");
        }

        account.setTotalExpense(safeAmount(account.getTotalExpense()).add(amount));
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        Withdraw withdraw = new Withdraw();
        withdraw.setWithdrawNo("W" + IdUtil.getSnowflakeNextIdStr());
        withdraw.setUserId(userId);
        withdraw.setRealName(dto.getRealName().trim());
        withdraw.setAccountNo(dto.getAccountNo().trim());
        withdraw.setAccountType(accountType);
        withdraw.setAmount(amount);
        withdraw.setFee(fee);
        withdraw.setActualAmount(actualAmount);
        withdraw.setStatus(0);
        withdrawMapper.insert(withdraw);

        BigDecimal balance = accountType == 1 ? account.getCashBalance() : account.getPointBalance();
        String remark = accountType == 1
                ? "现金提现申请，收款人：" + dto.getRealName()
                : "积分提现申请，手续费：" + fee + "，收款人：" + dto.getRealName();
        saveFlow(userId, accountType, 2, amount, balance, "withdraw", withdraw.getId(), remark);

        log.info("提现申请成功: userId={}, withdrawId={}, amount={}, actualAmount={}",
                userId, withdraw.getId(), amount, actualAmount);
        return withdraw.getId();
    }

    private void validateWithdrawRisk(Long userId, BigDecimal amount) {
        if (maxPendingWithdrawCount > 0) {
            Long pendingCount = withdrawMapper.selectCount(new LambdaQueryWrapper<Withdraw>()
                    .eq(Withdraw::getUserId, userId)
                    .in(Withdraw::getStatus, 0, 1));
            if (pendingCount != null && pendingCount >= maxPendingWithdrawCount) {
                throw new BizException("待处理提现申请过多，请等待平台处理后再提交");
            }
        }

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime startOfNextDay = startOfDay.plusDays(1);
        List<Withdraw> todayWithdraws = withdrawMapper.selectList(new LambdaQueryWrapper<Withdraw>()
                .eq(Withdraw::getUserId, userId)
                .ge(Withdraw::getCreateTime, startOfDay)
                .lt(Withdraw::getCreateTime, startOfNextDay)
                .ne(Withdraw::getStatus, 3));

        if (dailyWithdrawCountLimit > 0 && todayWithdraws.size() >= dailyWithdrawCountLimit) {
            throw new BizException("今日提现次数已达上限，请明日再试");
        }

        if (dailyWithdrawAmountLimit != null && dailyWithdrawAmountLimit.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal todayAmount = todayWithdraws.stream()
                    .map(Withdraw::getAmount)
                    .map(this::safeAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (todayAmount.add(amount).compareTo(dailyWithdrawAmountLimit) > 0) {
                throw new BizException("今日提现总额不能超过" + dailyWithdrawAmountLimit + "元");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeAmount(Long userId, BigDecimal amount, String bizType, Long refId) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("冻结金额必须大于0");
        }
        if (hasRecordedFlow(userId, 1, 3, bizType, refId)) {
            log.warn("冻结流水已存在，跳过重复冻结: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);

        // 检查余额是否足够
        if (safeAmount(account.getCashBalance()).compareTo(amount) < 0) {
            throw new BizException("现金账户余额不足");
        }

        // 更新账户
        account.setCashBalance(safeAmount(account.getCashBalance()).subtract(amount));
        account.setFrozenAmount(safeAmount(account.getFrozenAmount()).add(amount));
        int rows = accountMapper.updateById(account);

        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        // 记录流水
        saveFlow(userId, 1, 3, amount, account.getCashBalance(), bizType, refId, "冻结金额");
        saveFlow(userId, 3, 1, amount, account.getFrozenAmount(), bizType, refId, "冻结金额");

        log.info("冻结金额成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeAmount(Long userId, BigDecimal amount, String bizType, Long refId) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("解冻金额必须大于0");
        }
        if (hasRecordedFlow(userId, 3, 4, bizType, refId)) {
            log.warn("解冻流水已存在，跳过重复解冻: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);

        // 检查冻结金额是否足够
        if (safeAmount(account.getFrozenAmount()).compareTo(amount) < 0) {
            throw new BizException("冻结金额不足");
        }

        // 更新账户
        account.setFrozenAmount(safeAmount(account.getFrozenAmount()).subtract(amount));
        account.setCashBalance(safeAmount(account.getCashBalance()).add(amount));
        int rows = accountMapper.updateById(account);

        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        // 记录流水
        saveFlow(userId, 3, 4, amount, account.getFrozenAmount(), bizType, refId, "解冻金额");
        saveFlow(userId, 1, 1, amount, account.getCashBalance(), bizType, refId, "解冻金额");

        log.info("解冻金额成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleFrozenAmount(Long userId, BigDecimal amount, String bizType, Long refId, String remark) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("结算金额必须大于0");
        }
        if (hasRecordedFlow(userId, 3, 2, bizType, refId)) {
            log.warn("冻结结算流水已存在，跳过重复结算: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);
        if (safeAmount(account.getFrozenAmount()).compareTo(amount) < 0) {
            throw new BizException("冻结金额不足");
        }

        account.setFrozenAmount(safeAmount(account.getFrozenAmount()).subtract(amount));
        account.setTotalExpense(safeAmount(account.getTotalExpense()).add(amount));
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        saveFlow(userId, 3, 2, amount, account.getFrozenAmount(), bizType, refId, remark);

        log.info("冻结金额结算成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void debitCash(Long userId, BigDecimal amount, String bizType, Long refId, String remark) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("扣款金额必须大于0");
        }
        if (hasRecordedFlow(userId, 1, 2, bizType, refId)) {
            log.warn("现金扣款流水已存在，跳过重复扣款: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);
        if (safeAmount(account.getCashBalance()).compareTo(amount) < 0) {
            throw new BizException("现金可用余额不足");
        }

        account.setCashBalance(safeAmount(account.getCashBalance()).subtract(amount));
        account.setTotalExpense(safeAmount(account.getTotalExpense()).add(amount));
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        saveFlow(userId, 1, 2, amount, account.getCashBalance(), bizType, refId, remark);

        log.info("现金扣款成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void creditCash(Long userId, BigDecimal amount, String bizType, Long refId, String remark) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("入账金额必须大于0");
        }
        if (hasRecordedFlow(userId, 1, 1, bizType, refId)) {
            log.warn("现金入账流水已存在，跳过重复入账: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);
        account.setCashBalance(safeAmount(account.getCashBalance()).add(amount));
        account.setTotalIncome(safeAmount(account.getTotalIncome()).add(amount));
        int rows = accountMapper.updateById(account);
        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        saveFlow(userId, 1, 1, amount, account.getCashBalance(), bizType, refId, remark);

        log.info("现金入账成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void creditPoints(Long userId, BigDecimal amount, String bizType, Long refId, String remark) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("入账金额必须大于0");
        }
        if (hasRecordedFlow(userId, 2, 1, bizType, refId)) {
            log.warn("积分入账流水已存在，跳过重复入账: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);

        // 更新积分账户
        account.setPointBalance(safeAmount(account.getPointBalance()).add(amount));
        account.setTotalIncome(safeAmount(account.getTotalIncome()).add(amount));
        int rows = accountMapper.updateById(account);

        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        // 记录流水
        saveFlow(userId, 2, 1, amount, account.getPointBalance(), bizType, refId, remark);

        log.info("积分入账成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void debitPoints(Long userId, BigDecimal amount, String bizType, Long refId, String remark) {
        amount = normalizeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("扣除金额必须大于0");
        }
        if (hasRecordedFlow(userId, 2, 2, bizType, refId)) {
            log.warn("积分扣除流水已存在，跳过重复扣除: userId={}, bizType={}, refId={}", userId, bizType, refId);
            return;
        }

        Account account = getOrCreateAccount(userId);

        // 检查积分余额
        if (safeAmount(account.getPointBalance()).compareTo(amount) < 0) {
            throw new BizException("积分余额不足");
        }

        // 更新积分账户
        account.setPointBalance(safeAmount(account.getPointBalance()).subtract(amount));
        account.setTotalExpense(safeAmount(account.getTotalExpense()).add(amount));
        int rows = accountMapper.updateById(account);

        if (rows == 0) {
            throw new BizException("账户更新失败，请重试");
        }

        // 记录流水
        saveFlow(userId, 2, 2, amount, account.getPointBalance(), bizType, refId, remark);

        log.info("积分扣除成功: userId={}, amount={}, bizType={}, refId={}", userId, amount, bizType, refId);
    }

    /**
     * 获取或创建账户
     */
    private Account getOrCreateAccount(Long userId) {
        Account account = accountMapper.selectOne(new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId));

        if (account == null) {
            // 初始化账户
            account = new Account();
            account.setUserId(userId);
            account.setCashBalance(BigDecimal.ZERO);
            account.setFrozenAmount(BigDecimal.ZERO);
            account.setPointBalance(BigDecimal.ZERO);
            account.setTotalIncome(BigDecimal.ZERO);
            account.setTotalExpense(BigDecimal.ZERO);
            accountMapper.insert(account);
            log.info("初始化用户账户: userId={}", userId);
        }

        normalizeAccount(account);
        return account;
    }

    private void normalizeAccount(Account account) {
        boolean changed = false;
        if (account.getCashBalance() == null) {
            account.setCashBalance(BigDecimal.ZERO);
            changed = true;
        }
        if (account.getFrozenAmount() == null) {
            account.setFrozenAmount(BigDecimal.ZERO);
            changed = true;
        }
        if (account.getPointBalance() == null) {
            account.setPointBalance(BigDecimal.ZERO);
            changed = true;
        }
        if (account.getTotalIncome() == null) {
            account.setTotalIncome(BigDecimal.ZERO);
            changed = true;
        }
        if (account.getTotalExpense() == null) {
            account.setTotalExpense(BigDecimal.ZERO);
            changed = true;
        }
        if (changed && account.getId() != null) {
            accountMapper.updateById(account);
        }
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    /**
     * 保存流水记录
     */
    private void saveFlow(Long userId, Integer accountType, Integer flowType,
                         BigDecimal amount, BigDecimal balance,
                         String bizType, Long refId, String remark) {
        if (hasRecordedFlow(userId, accountType, flowType, bizType, refId)) {
            log.warn("账户流水已存在，跳过重复记录: userId={}, accountType={}, flowType={}, bizType={}, refId={}",
                    userId, accountType, flowType, bizType, refId);
            return;
        }
        AccountFlow flow = new AccountFlow();
        flow.setFlowNo("F" + IdUtil.getSnowflakeNextIdStr());
        flow.setUserId(userId);
        flow.setAccountType(accountType);
        flow.setFlowType(flowType);
        flow.setAmount(amount);
        flow.setBalance(balance);
        flow.setBizType(bizType);
        flow.setRefId(refId);
        flow.setRemark(remark);

        accountFlowMapper.insert(flow);
    }

    private boolean hasRecordedFlow(Long userId, Integer accountType, Integer flowType, String bizType, Long refId) {
        if (userId == null || accountType == null || flowType == null || bizType == null
                || bizType.trim().isEmpty() || refId == null) {
            return false;
        }
        Long count = accountFlowMapper.selectCount(new LambdaQueryWrapper<AccountFlow>()
                .eq(AccountFlow::getUserId, userId)
                .eq(AccountFlow::getAccountType, accountType)
                .eq(AccountFlow::getFlowType, flowType)
                .eq(AccountFlow::getBizType, bizType)
                .eq(AccountFlow::getRefId, refId));
        return count != null && count > 0;
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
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

    private void validateAccountType(Integer accountType) {
        if (accountType != null && accountType != 1 && accountType != 2 && accountType != 3) {
            throw new BizException("账户类型错误");
        }
    }

    private void validateFlowType(Integer flowType) {
        if (flowType != null && flowType != 1 && flowType != 2 && flowType != 3 && flowType != 4) {
            throw new BizException("流水类型错误");
        }
    }

    private void validateWithdrawStatus(Integer status) {
        if (status != null && status != 0 && status != 1 && status != 2 && status != 3) {
            throw new BizException("提现状态错误");
        }
    }
}
