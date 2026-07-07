package com.yljn.business.privilege.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "权益流水")
public class RightsFlowVO {

    private Long id;

    private String flowNo;

    private Integer rightsType;

    private String rightsTypeText;

    private Integer flowType;

    private String flowTypeText;

    private Integer amount;

    private String amountText;

    private Integer balance;

    private String bizType;

    private Long refId;

    private String remark;

    private LocalDateTime createTime;
}
