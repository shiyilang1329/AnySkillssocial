package com.yljn.business.moment.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("moment")
public class Moment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String content;

    private String images;

    private String tags;

    private String location;

    private Integer likeCount;

    private Integer commentCount;

    private Integer rewardCount;

    private Integer status;

    private LocalDateTime createTime;

    private Integer deleted;
}
