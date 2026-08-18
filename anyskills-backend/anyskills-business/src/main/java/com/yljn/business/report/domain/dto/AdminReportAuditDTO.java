package com.yljn.business.report.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端申诉审核请求。
 */
@Data
@Schema(description = "管理端申诉审核请求")
public class AdminReportAuditDTO {

    @Schema(description = "审核结果 1成立 2不成立")
    @NotNull(message = "审核结果不能为空")
    @Min(value = 1, message = "审核结果错误")
    @Max(value = 2, message = "审核结果错误")
    private Integer status;

    @Schema(description = "处理备注")
    @Size(max = 255, message = "处理备注不能超过255字")
    private String auditRemark;
}
