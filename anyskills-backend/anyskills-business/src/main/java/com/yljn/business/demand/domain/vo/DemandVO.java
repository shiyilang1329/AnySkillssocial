package com.yljn.business.demand.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 需求详情VO
 * @author Kiro
 */
@Data
@Schema(description = "需求详情")
public class DemandVO {

    @Schema(description = "需求ID")
    private Long id;

    @Schema(description = "需求编号")
    private String demandNo;

    @Schema(description = "发布用户ID")
    private Long userId;

    @Schema(description = "发布用户昵称")
    private String userNickname;

    @Schema(description = "发布用户头像")
    private String userAvatar;

    @Schema(description = "会员等级")
    private Integer memberLevel;

    @Schema(description = "需求标题")
    private String title;

    @Schema(description = "需求类别ID")
    private Long categoryId;

    @Schema(description = "需求类别名称")
    private String categoryName;

    @Schema(description = "需求类型:1短期 2长期")
    private Integer demandType;

    @Schema(description = "需求类型名称:短期/长期")
    private String demandTypeName;

    @Schema(description = "需求描述")
    private String content;

    @Schema(description = "服务时间")
    private LocalDateTime serviceTime;

    @Schema(description = "服务地址")
    private String serviceAddress;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "悬赏金额")
    private BigDecimal rewardAmount;

    @Schema(description = "是否开启面试福利")
    private Integer interviewEnabled;

    @Schema(description = "面试福利金额")
    private BigDecimal interviewAmount;

    @Schema(description = "报名人数限制")
    private Integer enrollLimit;

    @Schema(description = "已报名人数")
    private Integer enrollCount;

    @Schema(description = "年龄范围")
    private String ageRange;

    @Schema(description = "性别限制:0不限 1男 2女")
    private Integer genderLimit;

    @Schema(description = "技能标签列表")
    private List<String> skillTags;

    @Schema(description = "图片列表")
    private List<String> images;

    @Schema(description = "是否置顶")
    private Integer isTop;

    @Schema(description = "状态:0下架 1招募中 2已满员 3已完成 4已取消")
    private Integer status;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;

    @Schema(description = "是否已报名")
    private Boolean hasEnrolled;

    @Schema(description = "是否已收藏")
    private Boolean isFavorited;

    @Schema(description = "距离当前位置米数")
    private Double distanceMeters;

    @Schema(description = "距离展示文案")
    private String distanceText;
}
