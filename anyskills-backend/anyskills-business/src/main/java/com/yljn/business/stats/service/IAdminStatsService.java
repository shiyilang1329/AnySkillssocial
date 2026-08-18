package com.yljn.business.stats.service;

import com.yljn.business.stats.domain.vo.DashboardVO;

/**
 * 管理端数据统计服务。
 */
public interface IAdminStatsService {

    DashboardVO getDashboard();

    DashboardVO getTrend(Integer days);
}
