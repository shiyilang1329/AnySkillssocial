package com.yljn.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户认证提交请求。
 */
@Data
@Schema(description = "用户认证提交请求")
public class UserAuthSubmitDTO {

    @Schema(description = "认证类型 1实名 2车产 3房产 4达人")
    @NotNull(message = "认证类型不能为空")
    @Min(value = 1, message = "认证类型错误")
    @Max(value = 4, message = "认证类型错误")
    private Integer authType;

    @Schema(description = "真实姓名")
    @Size(max = 64, message = "真实姓名不能超过64字")
    private String realName;

    @Schema(description = "身份证号")
    @Size(max = 32, message = "身份证号不能超过32字")
    private String idCard;

    @Schema(description = "认证图片")
    private List<String> certImages;
}
