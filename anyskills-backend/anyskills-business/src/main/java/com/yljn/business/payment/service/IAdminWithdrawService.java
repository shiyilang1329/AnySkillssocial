package com.yljn.business.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.dto.WithdrawAuditDTO;
import com.yljn.business.payment.domain.entity.Withdraw;

/**
 * 管理端提现服务。
 */
public interface IAdminWithdrawService {

    Page<Withdraw> getWithdrawList(Integer page, Integer size, Integer status, Integer accountType, Long userId);

    Withdraw getWithdrawDetail(Long id);

    void auditWithdraw(Long id, WithdrawAuditDTO dto);
}
