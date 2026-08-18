package com.yljn.business.moment.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "动态打赏请求")
public class MomentRewardDTO {

    @Schema(description = "打赏金额")
    @NotNull(message = "打赏金额不能为空")
    @DecimalMin(value = "1.00", message = "打赏金额最低1元")
    @DecimalMax(value = "9999.00", message = "打赏金额过大")
    private BigDecimal amount;
}
