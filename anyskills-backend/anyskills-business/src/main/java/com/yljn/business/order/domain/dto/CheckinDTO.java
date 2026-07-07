package com.yljn.business.order.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 打卡DTO
 * @author Kiro
 */
@Data
@Schema(description = "打卡请求")
public class CheckinDTO {

    @Schema(description = "订单ID", required = true)
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "打卡类型:1开始打卡 2结束打卡", required = true)
    @NotNull(message = "打卡类型不能为空")
    @Min(value = 1, message = "打卡类型不正确")
    @Max(value = 2, message = "打卡类型不正确")
    private Integer checkinType;

    @Schema(description = "经度", required = true)
    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @Schema(description = "纬度", required = true)
    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    @Schema(description = "打卡地址", required = true)
    @NotBlank(message = "打卡地址不能为空")
    @Size(max = 255, message = "打卡地址不能超过255字")
    private String address;

    @Schema(description = "打卡照片URL", required = true)
    @NotBlank(message = "打卡照片不能为空")
    @Size(max = 500, message = "打卡照片地址不能超过500字")
    private String photoUrl;
}
