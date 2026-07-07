package com.yljn.business.evaluation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价展示对象。
 */
@Data
@Schema(description = "评价信息")
public class EvaluationVO {

    private Long id;

    private Long orderId;

    private Long evaluatorId;

    private Long evaluateeId;

    private String evaluatorNickname;

    private String evaluatorAvatar;

    private Integer role;

    private Integer rating;

    private String content;

    private List<String> images;

    private Integer anonymous;

    private LocalDateTime createTime;
}
