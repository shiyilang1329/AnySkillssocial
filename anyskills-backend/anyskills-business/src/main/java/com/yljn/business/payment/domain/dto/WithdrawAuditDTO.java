package com.yljn.business.payment.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提现审核请求。
 */
@Data
public class WithdrawAuditDTO {

    /**
     * 审核动作:1通过 2完成 3驳回
     */
    @NotNull(message = "审核动作不能为空")
    @Min(value = 1, message = "审核动作参数错误")
    @Max(value = 3, message = "审核动作参数错误")
    private Integer action;
}
