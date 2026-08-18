package com.yljn.business.payment.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 提现申请请求。
 */
@Data
public class WithdrawDTO {

    /**
     * 账户类型:1现金 2积分
     */
    @NotNull(message = "账户类型不能为空")
    @Min(value = 1, message = "账户类型错误")
    @Max(value = 2, message = "账户类型错误")
    private Integer accountType;

    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", message = "提现金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "收款人姓名不能为空")
    @Size(max = 50, message = "收款人姓名不能超过50字")
    private String realName;

    @NotBlank(message = "收款账号不能为空")
    @Size(max = 100, message = "收款账号不能超过100字")
    private String accountNo;
}
