package com.yljn.business.stats.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端数据统计概览。
 */
@Data
public class DashboardVO {

    private Long totalUsers;
    private Long todayNewUsers;
    private Long totalOrders;
    private Long todayNewOrders;
    private BigDecimal totalAmount;
    private BigDecimal todayAmount;
    private Long totalDemands;
    private Long totalServices;
    private Long pendingWithdraws;
    private Long pendingAuths;
    private List<TrendItem> trends;

    @Data
    public static class TrendItem {
        private String date;
        private Long newUserCount;
        private Long newOrderCount;
        private BigDecimal orderAmount;
    }
}
