package com.yljn.business.moment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "动态评论")
public class MomentCommentVO {

    private Long id;

    private Long userId;

    private String userNickname;

    private String userAvatar;

    private String avatarText;

    private Long parentId;

    private String content;

    private Integer likeCount;

    private LocalDateTime createTime;
}
