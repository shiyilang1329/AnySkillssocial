package com.yljn.business.evaluation.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.util.List;

/**
 * 评价DTO
 * @author Kiro
 */
@Data
@Schema(description = "评价请求")
public class EvaluationDTO {

    @Schema(description = "订单ID", required = true)
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "评分:1-5星", required = true)
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1星")
    @Max(value = 5, message = "评分最高5星")
    private Integer rating;

    @Schema(description = "评价内容", required = true)
    @NotBlank(message = "评价内容不能为空")
    @Size(max = 500, message = "评价内容不能超过500字")
    private String content;

    @Schema(description = "评价图片列表")
    @Size(max = 6, message = "评价图片最多6张")
    private List<String> images;

    @Schema(description = "是否匿名:0否 1是")
    @Min(value = 0, message = "匿名参数错误")
    @Max(value = 1, message = "匿名参数错误")
    private Integer anonymous;
}
