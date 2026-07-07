package com.yljn.system.controller;

import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.common.core.utils.JwtUtils;
import com.yljn.system.domain.dto.AdminLoginDTO;
import com.yljn.system.domain.dto.ChangePasswordDTO;
import com.yljn.system.domain.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 管理端认证Controller。
 */
@Tag(name = "管理端认证", description = "管理端登录")
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private static final Long ADMIN_USER_ID = 0L;
    private static final String REDIS_TOKEN_KEY = "yljn:token:";
    private static final String ADMIN_LOGIN_FAIL_KEY = "yljn:admin:login_fail:";
    private static final int MAX_LOGIN_FAIL_COUNT = 5;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${yljn.admin.username:admin}")
    private String adminUsername;

    @Value("${yljn.admin.password:admin123456}")
    private String adminPassword;

    /** 运行时密码，支持修改密码功能（重启后恢复配置值） */
    private volatile String currentPassword = null;

    private String getEffectivePassword() {
        return currentPassword != null ? currentPassword : adminPassword;
    }

    @Operation(summary = "管理端登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody AdminLoginDTO dto) {
        String failKey = ADMIN_LOGIN_FAIL_KEY + dto.getUsername();
        String failCountText = redisTemplate.opsForValue().get(failKey);
        int failCount = failCountText == null ? 0 : Integer.parseInt(failCountText);
        if (failCount >= MAX_LOGIN_FAIL_COUNT) {
            throw new BizException("登录失败次数过多，请15分钟后再试");
        }

        if (!adminUsername.equals(dto.getUsername()) || !getEffectivePassword().equals(dto.getPassword())) {
            Long currentFailCount = redisTemplate.opsForValue().increment(failKey);
            if (currentFailCount != null && currentFailCount == 1) {
                redisTemplate.expire(failKey, 15, TimeUnit.MINUTES);
            }
            throw new BizException("管理员账号或密码错误");
        }
        redisTemplate.delete(failKey);

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "admin");
        String token = jwtUtils.generateToken(ADMIN_USER_ID, claims);
        redisTemplate.opsForValue().set(REDIS_TOKEN_KEY + ADMIN_USER_ID, token, 7, TimeUnit.DAYS);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(ADMIN_USER_ID);
        loginVO.setNickname("平台管理员");
        loginVO.setIsNewUser(false);
        return Result.success("登录成功", loginVO);
    }

    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public Result<?> changePassword(@Valid @RequestBody ChangePasswordDTO dto, jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId != 0L) {
            throw new BizException(403, "无管理端权限");
        }
        if (!getEffectivePassword().equals(dto.getOldPassword())) {
            throw new BizException("旧密码不正确");
        }
        if (dto.getNewPassword().length() < 6) {
            throw new BizException("新密码长度不能少于6位");
        }
        currentPassword = dto.getNewPassword();
        return Result.success("密码修改成功");
    }
}
