package com.yljn.business.privilege.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户权益流水。
 */
@Data
@TableName("t_rights_flow")
public class RightsFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String flowNo;

    private Long userId;

    /** 权益类型:1发布机会 2浏览次数 3联系方式解锁 4通用权益 5置顶次数 */
    private Integer rightsType;

    /** 流水类型:1增加 2扣减 3刷新/重置 */
    private Integer flowType;

    private Integer amount;

    private Integer balance;

    private String bizType;

    private Long refId;

    private String remark;

    private LocalDateTime createTime;
}
