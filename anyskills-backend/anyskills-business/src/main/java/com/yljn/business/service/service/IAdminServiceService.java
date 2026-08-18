package com.yljn.business.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.service.domain.entity.SkillService;

/**
 * 管理端服务管理服务。
 */
public interface IAdminServiceService {

    Page<SkillService> getServiceList(Integer page, Integer size, Integer status, Long userId, String keyword);

    SkillService getServiceDetail(Long id);

    void updateServiceStatus(Long id, Integer status);

    void updateServiceLevel(Long id, Integer level);
}
