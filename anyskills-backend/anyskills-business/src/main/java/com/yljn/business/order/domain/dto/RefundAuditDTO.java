package com.yljn.business.order.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 退款审核请求。
 */
@Data
public class RefundAuditDTO {

    /**
     * 审核动作:1退款（通过） 2驳回
     */
    @NotNull(message = "审核动作不能为空")
    @Min(value = 1, message = "审核动作参数错误")
    @Max(value = 2, message = "审核动作参数错误")
    private Integer action;

    /**
     * 审核备注
     */
    private String auditRemark;
}
