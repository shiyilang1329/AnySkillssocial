package com.yljn.business.chat.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "私信会话")
public class ConversationVO {

    @Schema(description = "对方用户ID")
    private Long peerId;

    @Schema(description = "对方昵称")
    private String peerNickname;

    @Schema(description = "对方头像")
    private String peerAvatar;

    @Schema(description = "最后一条消息")
    private String lastContent;

    @Schema(description = "最后消息类型:1文本 2图片")
    private Integer lastMessageType;

    @Schema(description = "最后消息时间")
    private LocalDateTime lastTime;

    @Schema(description = "未读数")
    private Long unreadCount;
}
