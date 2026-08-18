package com.yljn.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.dto.AdminUserStatusDTO;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import com.yljn.system.service.IAdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理端用户服务实现。
 */
@Service
public class AdminUserServiceImpl implements IAdminUserService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Page<User> getUserList(Integer page, Integer size, Integer status, String keyword) {
        if (status != null && status != 0 && status != 1) {
            throw new BizException("用户状态参数错误");
        }
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<User> userPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(item -> item
                    .like(User::getNickname, value)
                    .or()
                    .like(User::getPhone, value)
                    .or()
                    .like(User::getInviteCode, value));
        }

        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(userPage, wrapper);
    }

    @Override
    public User getUserDetail(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    @Override
    public void updateUserStatus(Long id, AdminUserStatusDTO dto) {
        Integer status = dto.getStatus();
        if (status != 0 && status != 1) {
            throw new BizException("用户状态参数错误");
        }

        User user = getUserDetail(id);
        user.setStatus(status);
        int rows = userMapper.updateById(user);
        if (rows == 0) {
            throw new BizException("用户状态更新失败，请重试");
        }
    }
}
