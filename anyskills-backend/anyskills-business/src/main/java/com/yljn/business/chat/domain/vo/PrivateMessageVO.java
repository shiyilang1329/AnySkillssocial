package com.yljn.business.chat.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "私信消息")
public class PrivateMessageVO {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "发送用户ID")
    private Long senderId;

    @Schema(description = "接收用户ID")
    private Long receiverId;

    @Schema(description = "消息类型:1文本 2图片")
    private Integer messageType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "是否已读")
    private Integer isRead;

    @Schema(description = "是否我发送")
    private Boolean mine;

    @Schema(description = "发送时间")
    private LocalDateTime createTime;
}
