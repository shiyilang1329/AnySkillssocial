package com.yljn.business.order.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.dto.RefundApplyCreateDTO;
import com.yljn.business.order.domain.dto.RefundAuditDTO;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.domain.entity.RefundApply;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.order.mapper.RefundApplyMapper;
import com.yljn.business.order.service.IAdminRefundService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端退款服务实现。
 */
@Service
public class AdminRefundServiceImpl implements IAdminRefundService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    /** 订单状态:6已退款 */
    private static final int ORDER_STATUS_REFUNDED = 6;
    /** 消息类型:系统消息 */
    private static final int MESSAGE_TYPE_SYSTEM = 1;

    @Autowired
    private RefundApplyMapper refundApplyMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IMessageService messageService;

    @Override
    public Page<RefundApply> getRefundList(Integer page, Integer size, Integer status, String orderNo, Long userId, String keyword) {
        if (status != null && (status < 0 || status > 2)) {
            throw new BizException("退款状态参数错误");
        }
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<RefundApply> refundPage = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<RefundApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(RefundApply::getStatus, status);
        }
        if (StringUtils.hasText(orderNo)) {
            wrapper.eq(RefundApply::getOrderNo, orderNo.trim());
        }
        if (userId != null) {
            wrapper.eq(RefundApply::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(RefundApply::getOrderNo, kw).or().like(RefundApply::getRefundReason, kw));
        }

        wrapper.orderByDesc(RefundApply::getCreateTime);
        Page<RefundApply> result = refundApplyMapper.selectPage(refundPage, wrapper);
        fillUserNicknames(result.getRecords());
        return result;
    }

    private void fillUserNicknames(List<RefundApply> records) {
        if (records == null || records.isEmpty()) return;
        List<Long> userIds = records.stream()
                .map(RefundApply::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) return;
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> nicknameMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getPhone() != null ? u.getPhone() : "用户" + u.getId()));
        for (RefundApply r : records) {
            r.setUserNickname(nicknameMap.getOrDefault(r.getUserId(), "用户" + r.getUserId()));
        }
    }

    @Override
    public RefundApply getRefundDetail(Long id) {
        RefundApply refund = refundApplyMapper.selectById(id);
        if (refund == null) {
            throw new BizException("退款申请不存在");
        }
        fillUserNicknames(List.of(refund));
        return refund;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundApply createRefundApply(RefundApplyCreateDTO dto) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        Integer orderStatus = order.getStatus();
        if (orderStatus != null && (orderStatus == 4 || orderStatus == 5 || orderStatus == ORDER_STATUS_REFUNDED)) {
            throw new BizException("该订单状态不可发起退款");
        }

        RefundApply pending = refundApplyMapper.selectOne(new LambdaQueryWrapper<RefundApply>()
                .eq(RefundApply::getOrderId, order.getId())
                .eq(RefundApply::getStatus, 0)
                .last("limit 1"));
        if (pending != null) {
            throw new BizException("该订单已有待审核的退款申请");
        }

        RefundApply apply = new RefundApply();
        apply.setRefundNo("R" + IdUtil.getSnowflakeNextIdStr());
        apply.setOrderId(order.getId());
        apply.setOrderNo(order.getOrderNo());
        apply.setUserId(order.getDemanderId());
        apply.setRefundAmount(order.getAmount());
        apply.setRefundReason(dto.getRefundReason());
        apply.setStatus(0);
        refundApplyMapper.insert(apply);
        return apply;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(Long adminId, Long id, RefundAuditDTO dto) {
        RefundApply refund = getRefundDetail(id);
        if (refund.getStatus() != null && refund.getStatus() != 0) {
            throw new BizException("该退款申请已处理");
        }

        String remark = dto.getAuditRemark() != null ? dto.getAuditRemark().trim() : "";

        // 驳回：仅记录，不执行资金变动
        if (dto.getAction() == 2) {
            refund.setStatus(2);
            refund.setAdminId(adminId);
            refund.setAuditRemark(remark);
            refundApplyMapper.updateById(refund);
            messageService.createMessage(refund.getUserId(), MESSAGE_TYPE_SYSTEM, "退款申请结果",
                    "订单 " + (refund.getOrderNo() != null ? refund.getOrderNo() : "") + " 的退款申请未通过。", null);
            return;
        }

        // 通过并退款
        if (dto.getAction() != 1) {
            throw new BizException("审核动作参数错误");
        }

        Order order = orderMapper.selectById(refund.getOrderId());
        if (order == null) {
            throw new BizException("关联订单不存在");
        }
        Integer orderStatus = order.getStatus();
        if (orderStatus != null && (orderStatus == 4 || orderStatus == 5)) {
            throw new BizException("该订单已取消/违约，无需退款");
        }

        Long demanderId = order.getDemanderId();
        BigDecimal amount = safeAmount(refund.getRefundAmount());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("退款金额异常");
        }

        if (orderStatus != null && orderStatus == 3) {
            // 已完成结算：退回需求方现金，并冲回服务方实际收入（平台佣金保留）
            accountService.creditCash(demanderId, amount, "refund", order.getId(), "订单退款：" + order.getOrderNo());
            BigDecimal providerIncome = safeAmount(order.getProviderIncome());
            if (providerIncome.compareTo(BigDecimal.ZERO) > 0) {
                accountService.debitCash(order.getProviderId(), providerIncome, "refund", order.getId(), "订单退款冲回：" + order.getOrderNo());
            }
        } else {
            // 未结算（0/1/2）：下单时资金冻结在需求方账户，解冻回可用余额
            accountService.unfreezeAmount(demanderId, amount, "refund", order.getId());
        }

        order.setStatus(ORDER_STATUS_REFUNDED);
        orderMapper.updateById(order);

        refund.setStatus(1);
        refund.setAdminId(adminId);
        refund.setAuditRemark(remark);
        refundApplyMapper.updateById(refund);

        messageService.createMessage(demanderId, MESSAGE_TYPE_SYSTEM, "订单退款处理",
                "订单 " + order.getOrderNo() + " 的退款已处理，金额已退回您的账户。",
                "/pages/order/detail?id=" + order.getId());
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}
