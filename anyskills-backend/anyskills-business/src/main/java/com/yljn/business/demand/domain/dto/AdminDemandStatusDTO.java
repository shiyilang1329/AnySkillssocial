package com.yljn.business.demand.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端需求状态更新请求。
 */
@Data
public class AdminDemandStatusDTO {

    /**
     * 状态:0下架 1招募中
     */
    @NotNull(message = "需求状态不能为空")
    @Min(value = 0, message = "需求状态参数错误")
    @Max(value = 1, message = "需求状态参数错误")
    private Integer status;
}
