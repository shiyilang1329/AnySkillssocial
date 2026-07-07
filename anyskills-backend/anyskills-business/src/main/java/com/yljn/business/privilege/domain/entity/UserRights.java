package com.yljn.business.privilege.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户权益实体类
 * @author Kiro
 */
@Data
@TableName("t_user_rights")
public class UserRights implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 剩余需求发布次数 */
    private Integer publishCount;

    /** 剩余主页浏览次数 */
    private Integer browseCount;

    /** 剩余联系方式解锁次数 */
    private Integer unlockCount;

    /** 通用权益次数 */
    private Integer generalCount;

    /** 剩余置顶次数(会员) */
    private Integer topCount;

    /** 浏览次数刷新日期 */
    private LocalDate browseResetDate;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 版本号 */
    private Integer version;
}
