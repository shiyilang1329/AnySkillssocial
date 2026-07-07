package com.yljn.business.report.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 订单申诉请求。
 */
@Data
@Schema(description = "订单申诉请求")
public class OrderAppealDTO {

    @Schema(description = "订单ID")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "申诉类型 1联系方式异常 2中介/诱导 3服务违规 4订单争议")
    @NotNull(message = "申诉类型不能为空")
    @Min(value = 1, message = "申诉类型错误")
    @Max(value = 4, message = "申诉类型错误")
    private Integer type;

    @Schema(description = "申诉说明")
    @NotBlank(message = "申诉说明不能为空")
    @Size(max = 1000, message = "申诉说明不能超过1000字")
    private String content;

    @Schema(description = "凭证图片")
    @Size(max = 3, message = "凭证图片最多上传3张")
    private List<String> images;
}
