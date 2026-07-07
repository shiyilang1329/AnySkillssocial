package com.yljn.business.service.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.yljn.business.contact.domain.vo.UserContactVO;

/**
 * 服务广场服务展示对象。
 */
@Data
@Schema(description = "服务详情")
public class ServiceVO {

    @Schema(description = "服务ID")
    private Long id;

    @Schema(description = "服务编号")
    private String serviceNo;

    @Schema(description = "发布用户ID")
    private Long userId;

    @Schema(description = "发布用户昵称")
    private String userNickname;

    @Schema(description = "发布用户头像")
    private String userAvatar;

    @Schema(description = "服务者手机号，已解锁后返回")
    private String contactPhone;

    @Schema(description = "服务者联系方式列表，已解锁后返回")
    private List<UserContactVO> contacts;

    @Schema(description = "联系方式是否已解锁:0否 1是")
    private Integer contactUnlocked;

    @Schema(description = "本次浏览是否消耗权益:0否 1是")
    private Integer browseCost;

    @Schema(description = "剩余浏览次数")
    private Integer remainingBrowseCount;

    @Schema(description = "会员等级")
    private Integer memberLevel;

    @Schema(description = "服务分区:0普通 1官方认证 2名人服务")
    private Integer level;

    @Schema(description = "服务标题")
    private String title;

    @Schema(description = "服务类别ID")
    private Long categoryId;

    @Schema(description = "服务描述")
    private String content;

    @Schema(description = "服务价格")
    private BigDecimal price;

    @Schema(description = "计价单位")
    private String priceUnit;

    @Schema(description = "服务区域")
    private String serviceArea;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "图片列表")
    private List<String> images;

    @Schema(description = "服务标签列表")
    private List<String> tags;

    @Schema(description = "是否置顶")
    private Integer isTop;

    @Schema(description = "状态:0下架 1上架")
    private Integer status;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "成交订单数")
    private Integer orderCount;

    @Schema(description = "评分")
    private BigDecimal rating;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;
}
