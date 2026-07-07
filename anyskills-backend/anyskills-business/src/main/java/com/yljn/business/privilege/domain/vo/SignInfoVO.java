package com.yljn.business.privilege.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

/**
 * 签到信息VO
 * @author Kiro
 */
@Data
@Schema(description = "签到信息")
public class SignInfoVO {

    @Schema(description = "今日是否已签到")
    private Boolean hasSigned;

    @Schema(description = "连续签到天数")
    private Integer continuousDays;

    @Schema(description = "本月已签到天数")
    private Integer monthSignCount;

    @Schema(description = "本月签到日期列表(格式:2026-07-01)")
    private List<String> signDates;

    @Schema(description = "本次签到奖励描述")
    private String rewardDesc;

    @Schema(description = "距离连续7天奖励还差几天")
    private Integer daysToReward;
}
