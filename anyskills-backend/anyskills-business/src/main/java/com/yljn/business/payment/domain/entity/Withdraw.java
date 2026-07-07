package com.yljn.business.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请实体。
 */
@Data
@TableName("withdraw")
public class Withdraw implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String withdrawNo;

    private Long userId;

    /** 用户昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String userNickname;

    private String realName;

    private String accountNo;

    /**
     * 账户类型:1现金 2积分
     */
    private Integer accountType;

    private BigDecimal amount;

    private BigDecimal fee;

    private BigDecimal actualAmount;

    /**
     * 状态:0待审 1通过 2完成 3驳回
     */
    private Integer status;

    private LocalDateTime createTime;
}
