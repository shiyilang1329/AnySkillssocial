package com.yljn.business.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.domain.dto.RefundApplyCreateDTO;
import com.yljn.business.order.domain.dto.RefundAuditDTO;
import com.yljn.business.order.domain.entity.RefundApply;

/**
 * 管理端退款服务。
 */
public interface IAdminRefundService {

    /**
     * 退款申请列表。
     */
    Page<RefundApply> getRefundList(Integer page, Integer size, Integer status, String orderNo, Long userId, String keyword);

    /**
     * 退款申请详情。
     */
    RefundApply getRefundDetail(Long id);

    /**
     * 创建退款申请（管理台代发起，申请人取订单需求方）。
     *
     * @param dto 创建参数（订单ID + 退款原因）
     * @return 退款申请
     */
    RefundApply createRefundApply(RefundApplyCreateDTO dto);

    /**
     * 审核退款。
     *
     * @param adminId 处理管理员ID
     * @param id      退款申请ID
     * @param dto     审核参数（action 1退款 / 2驳回 + 备注）
     */
    void auditRefund(Long adminId, Long id, RefundAuditDTO dto);
}
