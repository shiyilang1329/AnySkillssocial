package com.yljn.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.system.domain.dto.AdminUserStatusDTO;
import com.yljn.system.domain.entity.User;

/**
 * 管理端用户服务。
 */
public interface IAdminUserService {

    Page<User> getUserList(Integer page, Integer size, Integer status, String keyword);

    User getUserDetail(Long id);

    void updateUserStatus(Long id, AdminUserStatusDTO dto);
}
