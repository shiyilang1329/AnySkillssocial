package com.yljn.business.member.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台调整会员权益入参（按 delta 增减，可正可负）。
 */
@Data
@Schema(description = "会员权益调整")
public class MemberRightsAdjustDTO {

    @Schema(description = "浏览次数变动(正加负减)")
    private Integer browseDelta;

    @Schema(description = "解锁次数变动(正加负减)")
    private Integer unlockDelta;

    @Schema(description = "通用权益变动(正加负减)")
    private Integer generalDelta;

    @Schema(description = "置顶次数变动(正加负减)")
    private Integer topDelta;

    @Schema(description = "调整原因(选填，写入操作日志与权益流水)")
    private String reason;
}
