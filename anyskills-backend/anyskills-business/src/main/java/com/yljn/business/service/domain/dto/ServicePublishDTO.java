package com.yljn.business.service.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 服务发布请求。
 */
@Data
@Schema(description = "服务发布请求")
public class ServicePublishDTO {

    @Schema(description = "服务标题", required = true)
    @NotBlank(message = "服务标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100字")
    private String title;

    @Schema(description = "服务类别ID", required = true)
    @NotNull(message = "服务类别不能为空")
    private Long categoryId;

    @Schema(description = "服务描述")
    @Size(max = 2000, message = "服务描述不能超过2000字")
    private String content;

    @Schema(description = "服务价格", required = true)
    @NotNull(message = "服务价格不能为空")
    @DecimalMin(value = "0.00", message = "服务价格不能为负数")
    private BigDecimal price;

    @Schema(description = "计价单位")
    @Size(max = 20, message = "计价单位不能超过20字")
    private String priceUnit;

    @Schema(description = "服务区域")
    @NotBlank(message = "服务区域不能为空")
    @Size(max = 255, message = "服务区域不能超过255字")
    private String serviceArea;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "图片URL列表")
    @Size(max = 6, message = "图片最多上传6张")
    private List<String> images;

    @Schema(description = "服务标签列表")
    @Size(max = 10, message = "服务标签最多选择10个")
    private List<String> tags;

    @Schema(description = "服务分区:0普通 1官方认证 2名人服务")
    @Min(value = 0, message = "服务分区错误")
    @Max(value = 2, message = "服务分区错误")
    private Integer level;
}
