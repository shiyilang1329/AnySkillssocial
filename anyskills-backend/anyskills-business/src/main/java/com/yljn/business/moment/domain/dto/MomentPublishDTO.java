package com.yljn.business.moment.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "发布动态请求")
public class MomentPublishDTO {

    @Schema(description = "动态内容")
    @Size(max = 1000, message = "动态内容不能超过1000字")
    private String content;

    @Schema(description = "图片URL")
    @Size(max = 9, message = "最多上传9张图片")
    private List<String> images;

    @Schema(description = "技能标签")
    @Size(max = 10, message = "最多添加10个标签")
    private List<String> tags;

    @Schema(description = "位置信息")
    @Size(max = 255, message = "位置信息过长")
    private String location;
}
