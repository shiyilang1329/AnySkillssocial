package com.yljn.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.system.domain.dto.AdminLoginDTO;
import com.yljn.system.domain.entity.AdminUser;
import com.yljn.system.domain.vo.LoginVO;

/**
 * 管理端认证与管理员服务。
 */
public interface IAdminAuthService {

    /** 根据账号查询管理员（登录用） */
    AdminUser getByUsername(String username);

    /** 登录校验，返回 LoginVO（含角色） */
    LoginVO login(AdminLoginDTO dto);

    /** 修改当前管理员密码，返回重新签发的 token */
    String changePassword(Long adminId, String oldPassword, String newPassword);

    /** 管理员列表（超级管理员调用） */
    Page<AdminUser> listAdmins(Integer page, Integer size, Integer role, String keyword);

    /** 新增管理员（超级管理员调用） */
    Long createAdmin(String username, String password, Integer role);

    /** 修改角色/状态（超级管理员调用，operatorId 为操作人，用于防自残） */
    void updateAdmin(Long operatorId, Long id, Integer role, Integer status);

    /** 删除管理员（超级管理员调用） */
    void deleteAdmin(Long operatorId, Long id);

    /** 重置密码（超级管理员调用） */
    void resetPassword(Long id, String newPassword);

    /** 启动播种默认超级管理员（表为空时插入配置的默认账号） */
    void seedDefaultAdmin();
}
