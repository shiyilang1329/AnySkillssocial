package com.yljn.system.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端用户认证审核请求。
 */
@Data
public class AdminUserAuthAuditDTO {

    /**
     * 审核状态: 1通过 2驳回
     */
    @NotNull(message = "审核状态不能为空")
    @Min(value = 1, message = "审核状态错误")
    @Max(value = 2, message = "审核状态错误")
    private Integer status;

    @Size(max = 255, message = "审核备注不能超过255字")
    private String auditRemark;
}
