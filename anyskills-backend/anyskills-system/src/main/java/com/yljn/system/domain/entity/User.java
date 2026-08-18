package com.yljn.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * @author Kiro
 */
@Data
@TableName("t_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 微信openid */
    private String openid;

    /** 微信unionid */
    private String unionid;

    /** 手机号 */
    private String phone;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 性别 0未知 1男 2女 */
    private Integer gender;

    /** 生日 */
    private LocalDate birthday;

    /** 会员等级 0普通 1白银 2黄金 3黑金 */
    private Integer memberLevel;

    /** 会员到期时间(黑金为永久NULL) */
    private LocalDateTime memberExpire;

    /** 实名认证 0未认证 1已认证 */
    private Integer realNameAuth;

    /** 车产认证 0未认证 1已认证 */
    private Integer carAuth;

    /** 房产认证 0未认证 1已认证 */
    private Integer houseAuth;

    /** 达人认证 0未认证 1已认证 */
    private Integer talentAuth;

    /** 信用分 */
    private Integer creditScore;

    /** 违约次数 */
    private Integer violationCount;

    /** 状态 0封禁 1正常 */
    private Integer status;

    /** 本人邀请码 */
    private String inviteCode;

    /** 邀请人ID */
    private Long inviterId;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    /** 注册时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除 0否 1是 */
    @TableLogic
    private Integer deleted;
}
