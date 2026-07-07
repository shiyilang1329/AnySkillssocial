package com.yljn.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户认证记录展示对象。
 */
@Data
public class UserAuthVO {

    private Long id;

    private Long userId;

    private String nickname;

    private String phone;

    private Integer authType;

    private String authTypeText;

    private String realName;

    private String idCard;

    private String certImages;

    private Integer auditStatus;

    private String auditStatusText;

    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
