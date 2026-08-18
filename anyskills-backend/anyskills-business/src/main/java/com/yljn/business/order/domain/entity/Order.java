package com.yljn.business.order.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * @author Kiro
 */
@Data
@TableName("order_info")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 订单类型:1需求订单 2服务订单 */
    private Integer orderType;

    /** 来源ID(需求ID或服务ID) */
    private Long sourceId;

    /** 需求方/买家用户ID */
    private Long demanderId;

    /** 服务方/卖家用户ID */
    private Long providerId;

    /** 需求方昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String demanderNickname;

    /** 服务方昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String providerNickname;

    /** 订单金额 */
    private BigDecimal amount;

    /** 平台佣金(10%) */
    private BigDecimal commission;

    /** 服务方实际收入 */
    private BigDecimal providerIncome;

    /** 状态:0待打卡 1服务中 2待确认 3已完成 4已取消 5已违约 6已退款 */
    private Integer status;

    /** 需求方开始打卡:0否 1是 */
    private Integer demanderCheckin;

    /** 服务方开始打卡:0否 1是 */
    private Integer providerCheckin;

    /** 需求方结束打卡:0否 1是 */
    private Integer demanderCheckout;

    /** 服务方结束打卡:0否 1是 */
    private Integer providerCheckout;

    /** 结算时间 */
    private LocalDateTime settleTime;

    /** 积分解冻时间(成交后7日) */
    private LocalDateTime unfreezeTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
