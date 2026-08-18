package com.yljn.business.member.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端会员视图对象。
 */
@Data
@Schema(description = "管理端会员信息")
public class MemberAdminVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "有效会员等级:0普通 1白银 2黄金 3黑金")
    private Integer memberLevel;

    @Schema(description = "会员等级名称")
    private String memberLevelText;

    @Schema(description = "会员到期时间，黑金为永久(null)")
    private LocalDateTime memberExpire;

    @Schema(description = "是否永久会员")
    private Boolean permanent;

    @Schema(description = "用户状态:0封禁 1正常")
    private Integer status;

    @Schema(description = "剩余主页浏览次数")
    private Integer browseCount;

    @Schema(description = "剩余联系方式解锁次数")
    private Integer unlockCount;

    @Schema(description = "通用权益次数")
    private Integer generalCount;

    @Schema(description = "剩余置顶次数")
    private Integer topCount;
}
