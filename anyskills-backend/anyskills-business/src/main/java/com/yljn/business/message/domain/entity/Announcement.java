package com.yljn.business.message.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统公告。管理台创建并发布后，按推送范围扇出到用户消息箱（message, type=6）。
 */
@Data
@TableName("announcement")
public class Announcement implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 公告标题 */
    private String title;

    /** 公告正文 */
    private String content;

    /** 分类:1平台公告 2活动 3维护通知 */
    private Integer category;

    /** 推送范围:1全部 2需求方 3服务方 */
    private Integer target;

    /** 跳转链接（小程序页面路径，可空） */
    private String link;

    /** 状态:0草稿 1已发布 2已撤回 */
    private Integer status;

    /** 实际送达人数 */
    private Integer pushCount;

    /** 发布/操作管理员ID */
    private Long adminId;

    /** 发布时间 */
    private LocalDateTime publishTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
