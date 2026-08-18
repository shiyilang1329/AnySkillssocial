package com.yljn.business.order.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 退款申请创建请求（管理台代发起）。
 */
@Data
public class RefundApplyCreateDTO {

    /**
     * 关联订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 退款原因
     */
    private String refundReason;
}
