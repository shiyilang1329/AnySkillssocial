package com.yljn.system.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 邀请信息
 */
@Data
@Schema(description = "邀请信息")
public class InviteInfoVO {

    @Schema(description = "本人邀请码")
    private String inviteCode;

    @Schema(description = "累计邀请人数")
    private Long inviteCount;

    @Schema(description = "最近邀请用户")
    private List<InviteeVO> recentInvitees;

    @Data
    @Schema(description = "被邀请用户")
    public static class InviteeVO {

        @Schema(description = "用户ID")
        private Long userId;

        @Schema(description = "昵称")
        private String nickname;

        @Schema(description = "头像")
        private String avatar;

        @Schema(description = "注册时间")
        private LocalDateTime createTime;
    }
}
