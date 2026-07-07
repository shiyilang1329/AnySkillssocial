package com.yljn.business.search.domain.vo;

import com.yljn.business.demand.domain.vo.DemandVO;
import com.yljn.business.service.domain.vo.ServiceVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "用户公开主页")
public class UserPublicProfileVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "会员等级")
    private Integer memberLevel;

    @Schema(description = "实名认证")
    private Integer realNameAuth;

    @Schema(description = "车产认证")
    private Integer carAuth;

    @Schema(description = "房产认证")
    private Integer houseAuth;

    @Schema(description = "达人认证")
    private Integer talentAuth;

    @Schema(description = "信用分")
    private Integer creditScore;

    @Schema(description = "违约次数")
    private Integer violationCount;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;

    @Schema(description = "在售服务数")
    private Long serviceCount;

    @Schema(description = "招募需求数")
    private Long demandCount;

    @Schema(description = "粉丝数")
    private Long followerCount;

    @Schema(description = "关注数")
    private Long followingCount;

    @Schema(description = "是否已关注")
    private Boolean followed;

    @Schema(description = "最近服务")
    private List<ServiceVO> recentServices;

    @Schema(description = "最近需求")
    private List<DemandVO> recentDemands;
}
