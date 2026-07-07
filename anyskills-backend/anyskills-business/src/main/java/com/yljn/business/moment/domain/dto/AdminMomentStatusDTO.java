package com.yljn.business.moment.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端动态状态更新请求。
 */
@Data
public class AdminMomentStatusDTO {

    /**
     * 状态:0隐藏 1显示
     */
    @NotNull(message = "动态状态不能为空")
    @Min(value = 0, message = "动态状态参数错误")
    @Max(value = 1, message = "动态状态参数错误")
    private Integer status;
}
