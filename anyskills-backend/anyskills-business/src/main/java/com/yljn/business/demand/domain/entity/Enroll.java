package com.yljn.business.demand.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报名记录实体类
 * @author Kiro
 */
@Data
@TableName("enroll")
public class Enroll implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 报名ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 需求ID */
    private Long demandId;

    /** 报名用户ID */
    private Long userId;

    /** 报名视频URL */
    private String videoUrl;

    /** 报名留言 */
    private String message;

    /** 面试福利是否已发放:0否 1是 */
    private Integer interviewPaid;

    /** 获得的面试福利金额 */
    private BigDecimal interviewAmount;

    /** 联系方式是否已被解锁:0否 1是 */
    private Integer contactUnlocked;

    /** 状态:0待审核 1已通过 2已拒绝 3已取消 */
    private Integer status;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 报名时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
