package com.yljn.business.demand.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 需求报名DTO
 * @author Kiro
 */
@Data
@Schema(description = "需求报名请求")
public class EnrollDTO {

    @Schema(description = "需求ID", required = true)
    @NotNull(message = "需求ID不能为空")
    private Long demandId;

    @Schema(description = "报名视频URL(15-60秒)", required = true)
    @NotBlank(message = "报名视频不能为空")
    private String videoUrl;

    @Schema(description = "报名留言")
    @Size(max = 500, message = "留言不能超过500字")
    private String message;
}
