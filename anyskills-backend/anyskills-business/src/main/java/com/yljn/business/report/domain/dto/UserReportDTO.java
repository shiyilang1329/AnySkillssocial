package com.yljn.business.report.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "用户举报请求")
public class UserReportDTO {

    @Schema(description = "被举报用户ID")
    @NotNull(message = "被举报用户不能为空")
    private Long reportedId;

    @Schema(description = "举报类型 1联系方式异常 2中介/诱导 3服务违规 4其他")
    @NotNull(message = "举报类型不能为空")
    @Min(value = 1, message = "举报类型错误")
    @Max(value = 4, message = "举报类型错误")
    private Integer type;

    @Schema(description = "举报说明")
    @NotBlank(message = "举报说明不能为空")
    @Size(max = 1000, message = "举报说明不能超过1000字")
    private String content;

    @Schema(description = "凭证图片")
    @Size(max = 3, message = "凭证图片最多上传3张")
    private List<String> images;
}
