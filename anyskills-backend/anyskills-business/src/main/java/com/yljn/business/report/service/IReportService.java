package com.yljn.business.report.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.report.domain.dto.AdminReportAuditDTO;
import com.yljn.business.report.domain.dto.OrderAppealDTO;
import com.yljn.business.report.domain.dto.UserReportDTO;
import com.yljn.business.report.domain.vo.ReportVO;

/**
 * 举报/申诉服务。
 */
public interface IReportService {

    Long submitOrderAppeal(Long userId, OrderAppealDTO dto);

    Long submitUserReport(Long userId, UserReportDTO dto);

    Page<ReportVO> getMyReports(Long userId, Integer page, Integer size, Integer status);

    Page<ReportVO> getAdminReports(Integer page, Integer size, Integer status, Integer targetType, Long userId);

    ReportVO getAdminReportDetail(Long id);

    void auditReport(Long id, AdminReportAuditDTO dto);
}
