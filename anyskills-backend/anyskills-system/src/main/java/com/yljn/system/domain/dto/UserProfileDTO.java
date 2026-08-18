package com.yljn.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 用户资料更新请求。
 */
@Data
@Schema(description = "用户资料更新请求")
public class UserProfileDTO {

    @Schema(description = "昵称")
    @Size(max = 64, message = "昵称不能超过64字")
    private String nickname;

    @Schema(description = "头像URL")
    @Size(max = 255, message = "头像URL不能超过255字")
    private String avatar;

    @Schema(description = "手机号")
    @Size(max = 20, message = "手机号不能超过20字")
    private String phone;

    @Schema(description = "性别 0未知 1男 2女")
    @Min(value = 0, message = "性别参数错误")
    @Max(value = 2, message = "性别参数错误")
    private Integer gender;

    @Schema(description = "生日，格式yyyy-MM-dd")
    private LocalDate birthday;
}
