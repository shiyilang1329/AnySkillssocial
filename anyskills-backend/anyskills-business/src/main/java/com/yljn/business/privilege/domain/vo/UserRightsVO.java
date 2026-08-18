package com.yljn.business.privilege.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户权益VO
 * @author Kiro
 */
@Data
@Schema(description = "用户权益信息")
public class UserRightsVO {

    @Schema(description = "剩余需求发布次数")
    private Integer publishCount;

    @Schema(description = "剩余主页浏览次数")
    private Integer browseCount;

    @Schema(description = "剩余联系方式解锁次数")
    private Integer unlockCount;

    @Schema(description = "通用权益次数")
    private Integer generalCount;

    @Schema(description = "剩余置顶次数(会员)")
    private Integer topCount;

    @Schema(description = "浏览次数刷新时间(格式:2026-07-02)")
    private String browseResetDate;
}
