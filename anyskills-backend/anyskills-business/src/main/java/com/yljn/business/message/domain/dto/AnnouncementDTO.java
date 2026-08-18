package com.yljn.business.message.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 公告创建/编辑入参。
 */
@Data
public class AnnouncementDTO {

    @NotBlank(message = "公告标题不能为空")
    @Schema(description = "公告标题")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Schema(description = "公告正文")
    private String content;

    @NotNull(message = "请选择公告分类")
    @Schema(description = "分类:1平台公告 2活动 3维护通知")
    private Integer category;

    @NotNull(message = "请选择推送范围")
    @Schema(description = "推送范围:1全部 2需求方 3服务方")
    private Integer target;

    @Schema(description = "跳转链接（小程序页面路径，可空）")
    private String link;
}
