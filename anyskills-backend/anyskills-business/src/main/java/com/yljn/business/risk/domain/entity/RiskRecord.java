package com.yljn.business.risk.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 风控记录实体类（刷单/作弊检测命中）
 */
@Data
@TableName("risk_record")
public class RiskRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 规则编码: R001 自买自卖 R002 高频接单 */
    private String ruleCode;

    /** 规则名称 */
    private String ruleName;

    /** 风险等级: 1低 2中 3高 */
    private Integer riskLevel;

    /** 业务类型: 1订单 2用户 */
    private Integer bizType;

    /** 业务ID(订单ID或用户ID) */
    private Long bizId;

    /** 主责用户ID */
    private Long mainUserId;

    /** 关联用户ID(逗号分隔) */
    private String relatedUserIds;

    /** 证据描述(文本/JSON) */
    private String evidence;

    /** 状态: 0待处理 1已处理 2已忽略 */
    private Integer status;

    /** 处理管理员ID */
    private Long adminId;

    /** 处理备注 */
    private String handleRemark;

    /** 处理时间 */
    private LocalDateTime handleTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 主责用户昵称(非库字段，后台查询填充) */
    @TableField(exist = false)
    private String mainUserNickname;
}
