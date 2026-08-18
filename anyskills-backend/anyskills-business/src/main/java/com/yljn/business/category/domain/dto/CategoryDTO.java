package com.yljn.business.category.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 类别管理请求。
 */
@Data
public class CategoryDTO {

    @NotBlank(message = "类别名称不能为空")
    private String name;

    @NotNull(message = "类别类型不能为空")
    private Integer type;

    private Long parentId;

    private String icon;

    private Integer sort;

    private Integer status;
}
