package com.yljn.system.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录DTO
 * @author Kiro
 */
@Data
@Schema(description = "微信小程序登录请求")
public class WxLoginDTO {

    @Schema(description = "微信登录凭证code", required = true)
    @NotBlank(message = "code不能为空")
    private String code;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "性别:0未知 1男 2女")
    private Integer gender;

    @Schema(description = "邀请码")
    private String inviteCode;
}
