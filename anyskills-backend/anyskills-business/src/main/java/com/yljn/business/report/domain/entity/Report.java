package com.yljn.business.report.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 举报/申诉记录。
 */
@Data
@TableName("report")
public class Report implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long reporterId;

    private Long reportedId;

    private Integer targetType;

    private Long targetId;

    private Integer type;

    private String content;

    private String images;

    private Integer status;

    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
