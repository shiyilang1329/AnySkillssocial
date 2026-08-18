package com.yljn.business.demand.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求实体类
 * @author Kiro
 */
@Data
@TableName("demand")
public class Demand implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 需求ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 需求编号 */
    private String demandNo;

    /** 发布用户ID */
    private Long userId;

    /** 发布人昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String userNickname;

    /** 需求标题 */
    private String title;

    /** 需求类别ID */
    private Long categoryId;

    /** 需求类型:1短期 2长期 */
    private Integer demandType;

    /** 需求描述 */
    private String content;

    /** 服务时间 */
    private LocalDateTime serviceTime;

    /** 服务地址 */
    private String serviceAddress;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 悬赏金额 */
    private BigDecimal rewardAmount;

    /** 是否开启面试福利:0否 1是 */
    private Integer interviewEnabled;

    /** 面试福利金额 */
    private BigDecimal interviewAmount;

    /** 报名人数限制,0不限 */
    private Integer enrollLimit;

    /** 已报名人数 */
    private Integer enrollCount;

    /** 年龄下限 */
    private Integer ageMin;

    /** 年龄上限 */
    private Integer ageMax;

    /** 性别限制:0不限 1男 2女 */
    private Integer genderLimit;

    /** 技能要求标签,逗号分隔 */
    private String skillTags;

    /** 图片URL,逗号分隔 */
    private String images;

    /** 是否置顶:0否 1是 */
    private Integer isTop;

    /** 置顶到期时间 */
    private LocalDateTime topExpireTime;

    /** 状态:0下架 1招募中 2已满员 3已完成 4已取消 */
    private Integer status;

    /** 平台暂扣悬赏金额 */
    private BigDecimal frozenAmount;

    /** 浏览次数 */
    private Integer viewCount;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除:0否 1是 */
    @TableLogic
    private Integer deleted;
}
