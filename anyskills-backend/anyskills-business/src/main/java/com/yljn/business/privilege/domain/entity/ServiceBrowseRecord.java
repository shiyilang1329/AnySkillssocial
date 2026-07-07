package com.yljn.business.privilege.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 服务详情浏览扣权益记录。
 */
@Data
@TableName("service_browse_record")
public class ServiceBrowseRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long serviceId;

    private LocalDate browseDate;

    private Integer costRights;

    private LocalDateTime createTime;
}
