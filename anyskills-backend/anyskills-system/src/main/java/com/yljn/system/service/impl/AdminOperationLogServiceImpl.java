package com.yljn.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.system.domain.entity.AdminOperationLog;
import com.yljn.system.mapper.AdminOperationLogMapper;
import com.yljn.system.service.IAdminOperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理端操作日志服务实现。
 */
@Service
public class AdminOperationLogServiceImpl implements IAdminOperationLogService {

    @Autowired
    private AdminOperationLogMapper operationLogMapper;

    @Override
    public void record(Long adminId, String module, String action, String targetType, Long targetId, String remark) {
        AdminOperationLog log = new AdminOperationLog();
        log.setAdminId(adminId == null ? 0L : adminId);
        log.setModule(trim(module, 50));
        log.setAction(trim(action, 50));
        log.setTargetType(trim(targetType, 50));
        log.setTargetId(targetId);
        log.setRemark(trim(remark, 500));
        operationLogMapper.insert(log);
    }

    @Override
    public Page<AdminOperationLog> getLogList(Integer page, Integer size, String module, String action, Long adminId) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 10 : Math.min(size, 100);
        Page<AdminOperationLog> logPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<AdminOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.eq(AdminOperationLog::getModule, module.trim());
        }
        if (StringUtils.hasText(action)) {
            wrapper.eq(AdminOperationLog::getAction, action.trim());
        }
        if (adminId != null) {
            wrapper.eq(AdminOperationLog::getAdminId, adminId);
        }
        wrapper.orderByDesc(AdminOperationLog::getCreateTime).orderByDesc(AdminOperationLog::getId);
        return operationLogMapper.selectPage(logPage, wrapper);
    }

    private String trim(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
