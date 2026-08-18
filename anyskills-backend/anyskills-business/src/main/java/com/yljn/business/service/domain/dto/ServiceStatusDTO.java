package com.yljn.business.service.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 服务状态变更请求。
 */
@Data
@Schema(description = "服务状态变更请求")
public class ServiceStatusDTO {

    @Schema(description = "服务状态:0下架 1上架", required = true)
    @NotNull(message = "服务状态不能为空")
    private Integer status;
}
