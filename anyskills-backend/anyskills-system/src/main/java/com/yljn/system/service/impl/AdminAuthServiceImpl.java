package com.yljn.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.exception.BizException;
import com.yljn.common.core.utils.AdminAuth;
import com.yljn.system.domain.dto.AdminLoginDTO;
import com.yljn.system.domain.entity.AdminUser;
import com.yljn.system.domain.vo.LoginVO;
import com.yljn.system.mapper.AdminUserMapper;
import com.yljn.system.service.IAdminAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 管理端认证与管理员服务实现。
 */
@Slf4j
@Service
public class AdminAuthServiceImpl implements IAdminAuthService, ApplicationRunner {

    private static final String REDIS_ADMIN_TOKEN_KEY = "yljn:admin:token:";
    private static final String ADMIN_LOGIN_FAIL_KEY = "yljn:admin:login_fail:";
    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    private static final int TOKEN_DAYS = 7;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private com.yljn.common.core.utils.JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${yljn.admin.username:admin}")
    private String adminUsername;

    @Value("${yljn.admin.password:admin123456}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        // 应用启动后播种默认超级管理员，保证首次部署可登录
        seedDefaultAdmin();
    }

    @Override
    public void seedDefaultAdmin() {
        Long count = adminUserMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        AdminUser admin = new AdminUser();
        admin.setUsername(adminUsername);
        admin.setPassword(adminPassword);
        admin.setRole(AdminAuth.ROLE_SUPER);
        admin.setStatus(1);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        adminUserMapper.insert(admin);
        log.info("已播种默认超级管理员账号: {}", adminUsername);
    }

    @Override
    public AdminUser getByUsername(String username) {
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminUser::getUsername, username);
        return adminUserMapper.selectOne(wrapper);
    }

    @Override
    public LoginVO login(AdminLoginDTO dto) {
        String failKey = ADMIN_LOGIN_FAIL_KEY + dto.getUsername();
        String failCountText = redisTemplate.opsForValue().get(failKey);
        int failCount = failCountText == null ? 0 : Integer.parseInt(failCountText);
        if (failCount >= MAX_LOGIN_FAIL_COUNT) {
            throw new BizException("登录失败次数过多，请15分钟后再试");
        }

        AdminUser admin = getByUsername(dto.getUsername());
        if (admin == null || !passwordMatches(admin, dto.getPassword())) {
            redisTemplate.opsForValue().increment(failKey);
            redisTemplate.expire(failKey, 15, TimeUnit.MINUTES);
            throw new BizException("管理员账号或密码错误");
        }
        if (admin.getStatus() == null || admin.getStatus() == 0) {
            throw new BizException("账号已被禁用，请联系超级管理员");
        }
        redisTemplate.delete(failKey);

        String token = issueToken(admin);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(admin.getId());
        vo.setNickname(admin.getUsername());
        vo.setRole(admin.getRole());
        vo.setIsNewUser(false);
        return vo;
    }

    private String issueToken(AdminUser admin) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", admin.getRole());
        String token = jwtUtils.generateToken(admin.getId(), claims);
        redisTemplate.opsForValue().set(REDIS_ADMIN_TOKEN_KEY + admin.getId(), token, TOKEN_DAYS, TimeUnit.DAYS);
        return token;
    }

    private boolean passwordMatches(AdminUser admin, String input) {
        return admin.getPassword() != null && admin.getPassword().equals(input);
    }

    @Override
    public String changePassword(Long adminId, String oldPassword, String newPassword) {
        AdminUser admin = adminUserMapper.selectById(adminId);
        if (admin == null) {
            throw new BizException("管理员不存在");
        }
        if (!passwordMatches(admin, oldPassword)) {
            throw new BizException("旧密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException("新密码长度不能少于6位");
        }
        admin.setPassword(newPassword);
        admin.setUpdateTime(LocalDateTime.now());
        adminUserMapper.updateById(admin);
        // 重新签发 token 并覆盖 Redis，使旧 token 失效
        return issueToken(admin);
    }

    @Override
    public Page<AdminUser> listAdmins(Integer page, Integer size, Integer role, String keyword) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 10 : Math.min(size, 100);
        Page<AdminUser> pageObj = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<>();
        if (role != null) {
            wrapper.eq(AdminUser::getRole, role);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(AdminUser::getUsername, keyword.trim());
        }
        wrapper.orderByDesc(AdminUser::getCreateTime);
        return adminUserMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public Long createAdmin(String username, String password, Integer role) {
        if (!StringUtils.hasText(username)) {
            throw new BizException("账号不能为空");
        }
        if (password == null || password.length() < 6) {
            throw new BizException("密码长度不能少于6位");
        }
        if (role == null || (role != AdminAuth.ROLE_SUPER && role != AdminAuth.ROLE_NORMAL)) {
            throw new BizException("角色参数错误");
        }
        if (getByUsername(username.trim()) != null) {
            throw new BizException("该账号已存在");
        }
        AdminUser admin = new AdminUser();
        admin.setUsername(username.trim());
        admin.setPassword(password);
        admin.setRole(role);
        admin.setStatus(1);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        adminUserMapper.insert(admin);
        return admin.getId();
    }

    @Override
    public void updateAdmin(Long operatorId, Long id, Integer role, Integer status) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BizException("管理员不存在");
        }
        boolean self = id.equals(operatorId);
        if (role != null) {
            if (role != AdminAuth.ROLE_SUPER && role != AdminAuth.ROLE_NORMAL) {
                throw new BizException("角色参数错误");
            }
            // 不允许将自己从超级管理员降为普通管理员
            if (self && admin.getRole() == AdminAuth.ROLE_SUPER && role != AdminAuth.ROLE_SUPER) {
                throw new BizException("不能降低自己的管理员等级");
            }
            admin.setRole(role);
        }
        if (status != null) {
            if (status != 0 && status != 1) {
                throw new BizException("状态参数错误");
            }
            // 不允许禁用自己；不允许禁用唯一的超级管理员
            if (status == 0) {
                if (self) {
                    throw new BizException("不能禁用自己");
                }
                if (admin.getRole() == AdminAuth.ROLE_SUPER) {
                    throw new BizException("不能禁用超级管理员");
                }
            }
            admin.setStatus(status);
        }
        admin.setUpdateTime(LocalDateTime.now());
        adminUserMapper.updateById(admin);
    }

    @Override
    public void deleteAdmin(Long operatorId, Long id) {
        if (id.equals(operatorId)) {
            throw new BizException("不能删除自己");
        }
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BizException("管理员不存在");
        }
        if (admin.getRole() == AdminAuth.ROLE_SUPER) {
            Long superCount = adminUserMapper.selectCount(
                    new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getRole, AdminAuth.ROLE_SUPER));
            if (superCount != null && superCount <= 1) {
                throw new BizException("不能删除最后一个超级管理员");
            }
        }
        adminUserMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BizException("管理员不存在");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException("密码长度不能少于6位");
        }
        admin.setPassword(newPassword);
        admin.setUpdateTime(LocalDateTime.now());
        adminUserMapper.updateById(admin);
    }
}
