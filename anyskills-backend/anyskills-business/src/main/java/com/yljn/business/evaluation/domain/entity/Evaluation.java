package com.yljn.business.evaluation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价实体类
 * @author Kiro
 */
@Data
@TableName("evaluation")
public class Evaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 评价方用户ID */
    @TableField("from_user_id")
    private Long evaluatorId;

    /** 评价方昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String evaluatorNickname;

    /** 被评价方用户ID */
    @TableField("to_user_id")
    private Long evaluateeId;

    /** 被评价方昵称（非数据库字段，后台查询填充） */
    @TableField(exist = false)
    private String evaluateeNickname;

    /** 评价角色:1需求方评价 2服务方评价 */
    private Integer role;

    /** 评分:1-5星 */
    @TableField("score")
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 评价图片,逗号分隔 */
    private String images;

    /** 是否匿名:0否 1是 */
    private Integer anonymous;

    /** 创建时间 */
    private LocalDateTime createTime;
}
