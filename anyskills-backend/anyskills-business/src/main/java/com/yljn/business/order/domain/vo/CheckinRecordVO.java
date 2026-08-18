package com.yljn.business.order.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 打卡记录展示对象。
 */
@Data
@Schema(description = "打卡记录")
public class CheckinRecordVO {

    private Long id;

    private Long orderId;

    private Long userId;

    @Schema(description = "用户角色:1需求方 2服务方")
    private Integer userRole;

    private Integer checkinType;

    private BigDecimal longitude;

    private BigDecimal latitude;

    @Schema(description = "打卡地址")
    private String checkinAddress;

    @Schema(description = "打卡照片")
    private String checkinPhoto;

    @Schema(description = "打卡时间")
    private LocalDateTime checkinTime;
}
