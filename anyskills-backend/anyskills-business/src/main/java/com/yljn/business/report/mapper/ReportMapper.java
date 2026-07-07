package com.yljn.business.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yljn.business.report.domain.entity.Report;
import org.apache.ibatis.annotations.Mapper;

/**
 * 举报/申诉Mapper。
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {
}
