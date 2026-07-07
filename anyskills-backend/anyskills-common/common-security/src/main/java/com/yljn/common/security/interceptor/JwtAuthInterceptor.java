package com.yljn.common.security.interceptor;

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

        // 校验Redis中的token（防止同一账号多端登录/强制下线）
        String redisToken = redisTemplate.opsForValue().get(REDIS_TOKEN_KEY + userId);
        if (!token.equals(redisToken)) {
            log.warn("Token不匹配，可能已在其他设备登录: userId={}", userId);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"您的账号已在其他设备登录\"}");
            return false;
        }

        // 将userId存入request，后续Controller可以通过request.getAttribute("userId")获取
        request.setAttribute("userId", userId);

        // Token续期：如果剩余时间小于1小时，自动续期
        Long remainingTime = jwtUtils.getTokenRemainingTime(token);
        if (remainingTime > 0 && remainingTime < 3600) {
            redisTemplate.expire(REDIS_TOKEN_KEY + userId, 7, TimeUnit.DAYS);
            log.debug("Token自动续期: userId={}", userId);
        }

        return true;
    }
}
