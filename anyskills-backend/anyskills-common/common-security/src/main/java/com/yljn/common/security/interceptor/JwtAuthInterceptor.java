package com.yljn.common.security.interceptor;

import com.yljn.common.core.utils.AdminAuth;
import com.yljn.common.core.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * JWT认证拦截器
 * @author Kiro
 */
@Slf4j
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String REDIS_TOKEN_KEY = "yljn:token:";
    private static final String REDIS_ADMIN_TOKEN_KEY = "yljn:admin:token:";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // OPTIONS预检请求直接放行（CORS预检由CorsFilter处理）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从header中获取token
        String token = request.getHeader("Authorization");

        if (!StringUtils.hasText(token)) {
            log.warn("请求未携带token: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未授权，请先登录\"}");
            return false;
        }

        // 去除Bearer前缀
        if (token.startsWith(TOKEN_PREFIX)) {
            token = token.substring(TOKEN_PREFIX.length());
        }

        // 验证token
        if (!jwtUtils.validateToken(token)) {
            log.warn("Token验证失败: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"Token已过期，请重新登录\"}");
            return false;
        }

        // 从token中获取userId
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            log.warn("Token中未找到userId: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"Token无效\"}");
            return false;
        }

        // 区分管理端与小程序用户：管理端 token 携带 role(1/2)
        Integer role = jwtUtils.getRoleFromToken(token);
        boolean isAdmin = role != null && (role == AdminAuth.ROLE_SUPER || role == AdminAuth.ROLE_NORMAL);

        if (isAdmin) {
            // 管理端：Redis key 独立，避免与小程序用户 token 冲突/越权
            String redisToken = redisTemplate.opsForValue().get(REDIS_ADMIN_TOKEN_KEY + userId);
            if (!token.equals(redisToken)) {
                log.warn("管理端Token不匹配，可能已在其他设备登录: adminId={}", userId);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"您的账号已在其他设备登录\"}");
                return false;
            }
            // 注入管理端身份属性，供 AdminAuth 工具与 Controller 使用
            request.setAttribute("adminId", userId);
            request.setAttribute("adminRole", role);
            renewTokenIfNeeded(REDIS_ADMIN_TOKEN_KEY + userId, token);
        } else {
            // 小程序用户
            String redisToken = redisTemplate.opsForValue().get(REDIS_TOKEN_KEY + userId);
            if (!token.equals(redisToken)) {
                log.warn("Token不匹配，可能已在其他设备登录: userId={}", userId);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"您的账号已在其他设备登录\"}");
                return false;
            }
            // 注入小程序用户身份属性
            request.setAttribute("userId", userId);
            renewTokenIfNeeded(REDIS_TOKEN_KEY + userId, token);
        }

        return true;
    }

    /** Token续期：剩余时间小于1小时时自动续期 */
    private void renewTokenIfNeeded(String redisKey, String token) {
        Long remainingTime = jwtUtils.getTokenRemainingTime(token);
        if (remainingTime > 0 && remainingTime < 3600) {
            redisTemplate.expire(redisKey, 7, TimeUnit.DAYS);
            log.debug("Token自动续期: key={}", redisKey);
        }
    }
}
