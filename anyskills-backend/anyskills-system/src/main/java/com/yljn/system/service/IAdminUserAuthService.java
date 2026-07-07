package com.yljn.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.system.domain.dto.AdminUserAuthAuditDTO;
import com.yljn.system.domain.vo.UserAuthVO;

/**
 * 管理端用户认证审核服务。
 */
public interface IAdminUserAuthService {

    Page<UserAuthVO> getAuthList(Integer page, Integer size, Integer status, Integer authType, Long userId);

    UserAuthVO getAuthDetail(Long id);

    void auditAuth(Long id, AdminUserAuthAuditDTO dto);
}
