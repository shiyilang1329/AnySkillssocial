package com.yljn.business.order.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款申请实体。
 * 由需求方/买家发起（或管理台代发起），经超管审核后执行资金退回，并将关联订单置为已退款。
 */
@Data
@TableName("refund_apply")
public class RefundApply implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 退款单号 */
    private String refundNo;

    /** 关联订单ID */
    private Long orderId;

    /** 关联订单编号（冗余，便于列表展示） */
    private String orderNo;

    /** 退款申请人（需求方/买家）用户ID */
    private Long userId;

    /** 申请人昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String userNickname;

    /** 退款金额（下单时订单金额快照） */
    private BigDecimal refundAmount;

    /** 退款原因 */
    private String refundReason;

    /**
     * 状态:0待审核 1已退款 2已驳回
     */
    private Integer status;

    /** 处理管理员ID */
    private Long adminId;

    /** 审核备注 */
    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
