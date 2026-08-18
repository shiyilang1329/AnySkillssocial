package com.yljn.business.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户流水实体类
 * @author Kiro
 */
@Data
@TableName("t_account_flow")
public class AccountFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 流水号 */
    private String flowNo;

    /** 用户ID */
    private Long userId;

    /** 账户类型:1现金 2积分 3冻结 */
    private Integer accountType;

    /** 流水类型:1收入 2支出 3冻结 4解冻 */
    private Integer flowType;

    /** 变动金额 */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balance;

    /** 业务类型:recharge/withdraw/reward/commission/refund/penalty */
    private String bizType;

    /** 关联业务ID */
    private Long refId;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
