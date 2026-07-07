package com.yljn.business.order.domain.vo;

import com.yljn.business.evaluation.domain.vo.EvaluationVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情VO
 * @author Kiro
 */
@Data
@Schema(description = "订单详情")
public class OrderVO {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "订单类型:1需求订单 2服务订单")
    private Integer orderType;

    @Schema(description = "需求/服务标题")
    private String sourceTitle;

    @Schema(description = "需求方用户ID")
    private Long demanderId;

    @Schema(description = "需求方昵称")
    private String demanderNickname;

    @Schema(description = "需求方头像")
    private String demanderAvatar;

    @Schema(description = "需求方手机号")
    private String demanderPhone;

    @Schema(description = "服务方用户ID")
    private Long providerId;

    @Schema(description = "服务方昵称")
    private String providerNickname;

    @Schema(description = "服务方头像")
    private String providerAvatar;

    @Schema(description = "服务方手机号")
    private String providerPhone;

    @Schema(description = "订单金额")
    private BigDecimal amount;

    @Schema(description = "平台佣金")
    private BigDecimal commission;

    @Schema(description = "服务方实际收入")
    private BigDecimal providerIncome;

    @Schema(description = "状态:0待打卡 1服务中 2待确认 3已完成 4已取消 5已违约")
    private Integer status;

    @Schema(description = "需求方开始打卡")
    private Integer demanderCheckin;

    @Schema(description = "服务方开始打卡")
    private Integer providerCheckin;

    @Schema(description = "需求方结束打卡")
    private Integer demanderCheckout;

    @Schema(description = "服务方结束打卡")
    private Integer providerCheckout;

    @Schema(description = "服务时间")
    private LocalDateTime serviceTime;

    @Schema(description = "服务地址")
    private String serviceAddress;

    @Schema(description = "服务经度")
    private BigDecimal longitude;

    @Schema(description = "服务纬度")
    private BigDecimal latitude;

    @Schema(description = "结算时间")
    private LocalDateTime settleTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "当前用户角色:1需求方 2服务方")
    private Integer currentUserRole;

    @Schema(description = "打卡记录")
    private List<CheckinRecordVO> checkinRecords;

    @Schema(description = "评价列表")
    private List<EvaluationVO> evaluations;

    @Schema(description = "当前用户提交的评价")
    private EvaluationVO evaluation;

    @Schema(description = "当前用户是否已评价")
    private Boolean hasEvaluated;
}
