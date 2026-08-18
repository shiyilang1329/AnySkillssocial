package com.yljn.business.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户实体类
 * @author Kiro
 */
@Data
@TableName("t_account")
public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 现金账户余额(元) */
    private BigDecimal cashBalance;

    /** 冻结金额(元) */
    private BigDecimal frozenAmount;

    /** 积分账户余额(1积分=1元) */
    private BigDecimal pointBalance;

    /** 累计收入 */
    private BigDecimal totalIncome;

    /** 累计支出 */
    private BigDecimal totalExpense;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 版本号 */
    private Integer version;
}
