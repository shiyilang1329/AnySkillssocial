package com.yljn.business.service.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务广场服务实体。
 */
@Data
@TableName("service")
public class SkillService implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String serviceNo;

    private Long userId;

    /** 发布人昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String userNickname;

    private String title;

    private Long categoryId;

    private String content;

    private BigDecimal price;

    private String priceUnit;

    private String serviceArea;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String images;

    private String tags;

    /** 服务分区:0普通 1官方认证 2名人服务 */
    private Integer serviceLevel;

    private Integer isTop;

    private LocalDateTime topExpireTime;

    private Integer status;

    private Integer viewCount;

    private Integer orderCount;

    private BigDecimal rating;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
