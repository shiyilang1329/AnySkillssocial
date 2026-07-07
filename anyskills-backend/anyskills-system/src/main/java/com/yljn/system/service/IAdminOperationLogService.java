package com.yljn.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.system.domain.entity.AdminOperationLog;

/**
 * 管理端操作日志服务。
 */
public interface IAdminOperationLogService {

    void record(Long adminId, String module, String action, String targetType, Long targetId, String remark);

    Page<AdminOperationLog> getLogList(Integer page, Integer size, String module, String action, Long adminId);
}
