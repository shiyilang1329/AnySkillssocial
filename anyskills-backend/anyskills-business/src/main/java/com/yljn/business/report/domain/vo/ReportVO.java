package com.yljn.business.report.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报/申诉记录视图。
 */
@Data
@Schema(description = "举报/申诉记录")
public class ReportVO {

    private Long id;

    private Long reporterId;

    private String reporterNickname;

    private Long reportedId;

    private String reportedNickname;

    private Integer targetType;

    private Long targetId;

    private String targetTitle;

    private Integer type;

    private String typeText;

    private String content;

    private List<String> images;

    private Integer status;

    private String statusText;

    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
