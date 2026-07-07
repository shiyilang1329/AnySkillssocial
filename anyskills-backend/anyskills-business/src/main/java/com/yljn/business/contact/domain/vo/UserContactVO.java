package com.yljn.business.contact.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "用户联系方式")
public class UserContactVO {

    @Schema(description = "联系方式ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "类型 1微信 2QQ 3手机 4与你APP")
    private Integer contactType;

    @Schema(description = "类型名称")
    private String contactTypeText;

    @Schema(description = "联系方式值")
    private String contactValue;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
