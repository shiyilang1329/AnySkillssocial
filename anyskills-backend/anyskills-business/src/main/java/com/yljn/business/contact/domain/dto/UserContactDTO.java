package com.yljn.business.contact.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "用户联系方式提交参数")
public class UserContactDTO {

    @NotNull(message = "联系方式类型不能为空")
    @Min(value = 1, message = "联系方式类型不正确")
    @Max(value = 4, message = "联系方式类型不正确")
    @Schema(description = "类型 1微信 2QQ 3手机 4与你APP")
    private Integer contactType;

    @NotBlank(message = "联系方式不能为空")
    @Size(max = 128, message = "联系方式过长")
    @Schema(description = "联系方式值")
    private String contactValue;
}
