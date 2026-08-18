package com.yljn.business.member.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员状态。
 */
@Data
@Schema(description = "会员状态")
public class MemberStatusVO {

    @Schema(description = "会员等级:0普通 1白银 2黄金 3黑金")
    private Integer memberLevel;

    @Schema(description = "会员等级名称")
    private String memberLevelText;

    @Schema(description = "会员到期时间，黑金为永久")
    private LocalDateTime memberExpire;

    @Schema(description = "是否永久会员")
    private Boolean permanent;

    @Schema(description = "现金余额")
    private BigDecimal cashBalance;

    @Schema(description = "剩余主页浏览次数")
    private Integer browseCount;

    @Schema(description = "剩余联系方式解锁次数")
    private Integer unlockCount;

    @Schema(description = "通用权益次数")
    private Integer generalCount;

    @Schema(description = "剩余置顶次数")
    private Integer topCount;
}
