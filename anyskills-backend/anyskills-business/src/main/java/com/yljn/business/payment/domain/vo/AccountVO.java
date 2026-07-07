package com.yljn.business.payment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 账户信息VO
 * @author Kiro
 */
@Data
@Schema(description = "账户信息")
public class AccountVO {

    @Schema(description = "现金账户余额/可用现金")
    private BigDecimal cashBalance;

    @Schema(description = "冻结金额")
    private BigDecimal frozenAmount;

    @Schema(description = "积分账户余额")
    private BigDecimal pointBalance;

    @Schema(description = "累计收入")
    private BigDecimal totalIncome;

    @Schema(description = "累计支出")
    private BigDecimal totalExpense;

    @Schema(description = "可用余额")
    private BigDecimal availableBalance;
}
