package com.yljn.business.demand.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 需求发布DTO
 * @author Kiro
 */
@Data
@Schema(description = "需求发布请求")
public class DemandPublishDTO {

    @Schema(description = "需求标题", required = true)
    @NotBlank(message = "需求标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100字")
    private String title;

    @Schema(description = "需求类型:1短期 2长期", required = true)
    @NotNull(message = "需求类型不能为空")
    @Min(value = 1, message = "需求类型错误")
    @Max(value = 2, message = "需求类型错误")
    private Integer demandType;

    @Schema(description = "需求类别ID", required = true)
    @NotNull(message = "需求类别不能为空")
    private Long categoryId;

    @Schema(description = "需求描述")
    @Size(max = 2000, message = "需求描述不能超过2000字")
    private String content;

    @Schema(description = "服务时间(格式:2026-07-03 14:00:00)", required = true)
    @NotBlank(message = "服务时间不能为空")
    private String serviceTime;

    @Schema(description = "服务地址", required = true)
    @NotBlank(message = "服务地址不能为空")
    private String serviceAddress;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "悬赏金额(元)", required = true)
    @NotNull(message = "悬赏金额不能为空")
    @DecimalMin(value = "0.00", message = "悬赏金额不能小于0元")
    private BigDecimal rewardAmount;

    @Schema(description = "是否开启面试福利:0否 1是")
    @Min(value = 0, message = "面试福利参数错误")
    @Max(value = 1, message = "面试福利参数错误")
    private Integer interviewEnabled;

    @Schema(description = "面试福利金额(5-20元)")
    @DecimalMin(value = "5.00", message = "面试福利最低5元")
    @DecimalMax(value = "20.00", message = "面试福利最高20元")
    private BigDecimal interviewAmount;

    @Schema(description = "报名人数限制,0不限")
    @Min(value = 0, message = "报名人数不能小于0")
    private Integer enrollLimit;

    @Schema(description = "最小年龄")
    @Min(value = 18, message = "年龄不能低于18岁")
    private Integer ageMin;

    @Schema(description = "最大年龄")
    @Max(value = 100, message = "年龄不能超过100岁")
    private Integer ageMax;

    @Schema(description = "性别限制:0不限 1男 2女")
    @Min(value = 0, message = "性别限制参数错误")
    @Max(value = 2, message = "性别限制参数错误")
    private Integer genderLimit;

    @Schema(description = "技能标签列表")
    @Size(max = 10, message = "技能标签最多10个")
    private List<String> skillTags;

    @Schema(description = "图片URL列表")
    @Size(max = 6, message = "图片最多6张")
    private List<String> images;

    @Schema(description = "是否置顶:0否 1是(仅会员)")
    @Min(value = 0, message = "置顶参数错误")
    @Max(value = 1, message = "置顶参数错误")
    private Integer isTop;
}
