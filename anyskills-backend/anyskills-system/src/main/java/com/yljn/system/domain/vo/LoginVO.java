package com.yljn.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录返回VO
 * @author Kiro
 */
@Data
@Schema(description = "登录返回信息")
public class LoginVO {

    @Schema(description = "JWT token")
    private String token;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "管理端角色:1超级管理员 2普通管理员（仅管理端登录返回）")
    private Integer role;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "会员等级:0普通 1白银 2黄金 3黑金")
    private Integer memberLevel;

    @Schema(description = "是否新用户")
    private Boolean isNewUser;
}
