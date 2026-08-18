package com.yljn.business.privilege.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 联系方式解锁记录。
 */
@Data
@TableName("unlock_record")
public class UnlockRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long targetUserId;

    private Integer scene;

    private Long refId;

    private Integer costRights;

    private LocalDateTime createTime;
}
