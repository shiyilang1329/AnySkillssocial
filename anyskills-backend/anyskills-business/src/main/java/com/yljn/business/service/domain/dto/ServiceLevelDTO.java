package com.yljn.business.service.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端设置服务分区。
 */
@Data
public class ServiceLevelDTO {

    /** 0普通 1官方认证 2名人服务 */
    @NotNull(message = "服务分区不能为空")
    @Min(value = 0, message = "服务分区错误")
    @Max(value = 2, message = "服务分区错误")
    private Integer level;
}
