package com.yljn.business.privilege.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到记录实体类
 * @author Kiro
 */
@Data
@TableName("t_sign_record")
public class SignRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 签到日期 */
    private LocalDate signDate;

    /** 连续签到天数 */
    private Integer continuousDays;

    /** 奖励说明 */
    private String rewardDesc;

    /** 签到时间 */
    private LocalDateTime createTime;
}
