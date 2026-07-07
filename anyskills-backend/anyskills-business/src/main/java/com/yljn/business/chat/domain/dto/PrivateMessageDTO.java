package com.yljn.business.chat.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "发送私信请求")
public class PrivateMessageDTO {

    @NotNull(message = "消息类型不能为空")
    @Schema(description = "消息类型:1文本 2图片", defaultValue = "1")
    private Integer messageType = 1;

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 1000, message = "消息内容不能超过1000字")
    @Schema(description = "消息内容")
    private String content;
}
