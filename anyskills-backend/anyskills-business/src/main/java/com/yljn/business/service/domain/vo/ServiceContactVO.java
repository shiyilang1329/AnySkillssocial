package com.yljn.business.service.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import com.yljn.business.contact.domain.vo.UserContactVO;

/**
 * 服务联系方式。
 */
@Data
@Schema(description = "服务联系方式")
public class ServiceContactVO {

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "服务者ID")
    private Long providerId;

    @Schema(description = "服务者昵称")
    private String providerNickname;

    @Schema(description = "服务者手机号")
    private String phone;

    @Schema(description = "服务者联系方式列表")
    private List<UserContactVO> contacts;

    @Schema(description = "是否已解锁")
    private Integer contactUnlocked;

    @Schema(description = "剩余解锁次数")
    private Integer remainingUnlockCount;

    @Schema(description = "本次消耗权益次数")
    private Integer costRights;

    @Schema(description = "本次现金扣款金额")
    private BigDecimal costAmount;

    @Schema(description = "解锁成本类型:none/rights/cash")
    private String costType;
}
