package com.yljn.business.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.dto.WithdrawDTO;
import com.yljn.business.payment.domain.entity.AccountFlow;
import com.yljn.business.payment.domain.entity.Withdraw;
import com.yljn.business.payment.domain.vo.AccountVO;

import java.math.BigDecimal;

/**
 * 账户服务接口
 * @author Kiro
 */
public interface IAccountService {

    /**
     * 获取账户信息
     * @param userId 用户ID
     * @return 账户信息
     */
    AccountVO getAccountInfo(Long userId);

    /**
     * 获取账户流水
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param accountType 账户类型
     * @param flowType 流水类型
     * @return 流水列表
     */
    Page<AccountFlow> getFlowList(Long userId, Integer page, Integer size, Integer accountType, Integer flowType);

    /**
     * 获取账户流水详情
     * @param userId 用户ID
     * @param flowId 流水ID
     * @return 流水详情
     */
    AccountFlow getFlowDetail(Long userId, Long flowId);

    /**
     * 获取当前用户提现记录
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param status 提现状态
     * @return 提现记录
     */
    Page<Withdraw> getWithdrawList(Long userId, Integer page, Integer size, Integer status);

    /**
     * 充值
     * @param userId 用户ID
     * @param amount 充值金额
     */
    void recharge(Long userId, BigDecimal amount);

    /**
     * 提现申请
     * @param userId 用户ID
     * @param dto 提现参数
     * @return 提现申请ID
     */
    Long withdraw(Long userId, WithdrawDTO dto);

    /**
     * 冻结金额
     * @param userId 用户ID
     * @param amount 冻结金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     */
    void freezeAmount(Long userId, BigDecimal amount, String bizType, Long refId);

    /**
     * 解冻金额
     * @param userId 用户ID
     * @param amount 解冻金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     */
    void unfreezeAmount(Long userId, BigDecimal amount, String bizType, Long refId);

    /**
     * 结算冻结金额
     * @param userId 用户ID
     * @param amount 结算金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     * @param remark 备注
     */
    void settleFrozenAmount(Long userId, BigDecimal amount, String bizType, Long refId, String remark);

    /**
     * 扣除现金可用余额
     * @param userId 用户ID
     * @param amount 金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     * @param remark 备注
     */
    void debitCash(Long userId, BigDecimal amount, String bizType, Long refId, String remark);

    /**
     * 现金入账
     * @param userId 用户ID
     * @param amount 金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     * @param remark 备注
     */
    void creditCash(Long userId, BigDecimal amount, String bizType, Long refId, String remark);

    /**
     * 积分入账
     * @param userId 用户ID
     * @param amount 金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     * @param remark 备注
     */
    void creditPoints(Long userId, BigDecimal amount, String bizType, Long refId, String remark);

    /**
     * 积分扣除
     * @param userId 用户ID
     * @param amount 金额
     * @param bizType 业务类型
     * @param refId 关联业务ID
     * @param remark 备注
     */
    void debitPoints(Long userId, BigDecimal amount, String bizType, Long refId, String remark);
}
