package com.yljn.business.demand.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.yljn.business.contact.domain.vo.UserContactVO;

/**
 * 报名记录VO
 * @author Kiro
 */
@Data
@Schema(description = "报名记录")
public class EnrollVO {

    @Schema(description = "报名ID")
    private Long id;

    @Schema(description = "需求ID")
    private Long demandId;

    @Schema(description = "需求标题")
    private String demandTitle;

    @Schema(description = "悬赏金额")
    private BigDecimal rewardAmount;

    @Schema(description = "服务时间")
    private LocalDateTime serviceTime;

    @Schema(description = "服务地址")
    private String serviceAddress;

    @Schema(description = "关联订单ID")
    private Long orderId;

    @Schema(description = "报名用户ID")
    private Long userId;

    @Schema(description = "报名用户昵称")
    private String userNickname;

    @Schema(description = "报名用户头像")
    private String userAvatar;

    @Schema(description = "报名用户手机号，联系方式已解锁后返回")
    private String userPhone;

    @Schema(description = "报名用户联系方式列表，联系方式已解锁后返回")
    private List<UserContactVO> contacts;

    @Schema(description = "用户性别")
    private Integer userGender;

    @Schema(description = "用户年龄")
    private Integer userAge;

    @Schema(description = "会员等级")
    private Integer memberLevel;

    @Schema(description = "报名视频URL")
    private String videoUrl;

    @Schema(description = "报名留言")
    private String message;

    @Schema(description = "面试福利是否已发放")
    private Integer interviewPaid;

    @Schema(description = "获得的面试福利金额")
    private BigDecimal interviewAmount;

    @Schema(description = "联系方式是否已被解锁")
    private Integer contactUnlocked;

    @Schema(description = "本次解锁消耗的联系方式权益次数")
    private Integer contactUnlockCost;

    @Schema(description = "当前发布者剩余联系方式解锁次数")
    private Integer remainingUnlockCount;

    @Schema(description = "状态:0待审核 1已通过 2已拒绝 3已取消")
    private Integer status;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "报名时间")
    private LocalDateTime createTime;
}
