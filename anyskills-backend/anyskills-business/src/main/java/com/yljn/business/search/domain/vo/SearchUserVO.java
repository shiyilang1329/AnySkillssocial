package com.yljn.business.search.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "搜索用户结果")
public class SearchUserVO {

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
}
