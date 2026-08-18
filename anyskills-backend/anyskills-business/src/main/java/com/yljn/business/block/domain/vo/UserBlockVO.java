package com.yljn.business.block.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 拉黑用户视图。
 */
@Data
public class UserBlockVO {

    private Long id;

    private Long blockedId;

    private String nickname;

    private String avatar;

    private LocalDateTime createTime;
}
