package com.yljn.system.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端用户状态更新请求。
 */
@Data
public class AdminUserStatusDTO {

    /**
     * 状态:0封禁 1正常
     */
    @NotNull(message = "用户状态不能为空")
    @Min(value = 0, message = "用户状态参数错误")
    @Max(value = 1, message = "用户状态参数错误")
    private Integer status;
}
