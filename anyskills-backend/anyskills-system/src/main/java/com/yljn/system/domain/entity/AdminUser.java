package com.yljn.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理端管理员账号。
 *
 * <p>说明：密码采用明文存储，与历史配置（admin/admin123456）零迁移兼容。
 * 后续若升级安全等级，可改为 BCrypt，并在登录与改密处同步调整。
 */
@Data
@TableName("t_admin_user")
public class AdminUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 登录账号 */
    private String username;

    /** 登录密码（明文，与现有配置兼容） */
    @JsonIgnore
    private String password;

    /** 角色 1超级管理员 2普通管理员 */
    private Integer role;

    /** 状态 0禁用 1启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
