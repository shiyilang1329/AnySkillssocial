package com.yljn.business.order.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 打卡记录实体类
 * @author Kiro
 */
@Data
@TableName("checkin_record")
public class CheckinRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 打卡ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 打卡用户ID */
    private Long userId;

    /** 打卡类型:1开始打卡 2结束打卡 */
    private Integer checkinType;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 打卡地址 */
    private String address;

    /** 打卡照片URL */
    private String photoUrl;

    /** 打卡时间 */
    private LocalDateTime createTime;
}
