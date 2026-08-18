package com.yljn.business.moment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "动态")
public class MomentVO {

    private Long id;

    private Long userId;

    private String userNickname;

    private String userAvatar;

    private String avatarText;

    private Integer memberLevel;

    private String content;

    private List<String> images;

    private List<String> tags;

    private String location;

    private Integer likeCount;

    private Integer commentCount;

    private Integer rewardCount;

    private Integer status;

    private Integer deleted;

    private Boolean liked;

    private LocalDateTime createTime;

    private List<MomentCommentVO> comments;
}
