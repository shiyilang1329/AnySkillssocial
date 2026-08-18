package com.yljn.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的轻量接口限频拦截器。
 */
@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final String KEY_PREFIX = "yljn:rate:";
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private final StringRedisTemplate redisTemplate;

    @Value("${yljn.rate-limit.enabled:true}")
    private boolean enabled;

    private final List<Rule> rules = List.of(
            new Rule("POST", "/api/auth/wx/login", 10, 60),
            new Rule("POST", "/api/admin/auth/login", 10, 900),
            new Rule("POST", "/api/demand/publish", 5, 60),
            new Rule("POST", "/api/service/publish", 5, 60),
            new Rule("POST", "/api/enroll/apply", 10, 60),
            new Rule("POST", "/api/moment/publish", 10, 60),
            new Rule("POST", "/api/moment/*/comment", 30, 60),
            new Rule("POST", "/api/chat/*/messages", 30, 60),
            new Rule("POST", "/api/evaluation/submit", 10, 60),
            new Rule("POST", "/api/report/**", 10, 60),
            new Rule("POST", "/api/order/**", 30, 60),
            new Rule("POST", "/api/file/upload/**", 30, 60),
            new Rule("POST", "/api/**", 60, 60)
    );

    public RateLimitInterceptor(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!enabled || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        Rule rule = matchRule(request);
        if (rule == null) {
            return true;
        }

        String key = buildKey(request, rule);
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count != null && count == 1) {
                redisTemplate.expire(key, rule.windowSeconds(), TimeUnit.SECONDS);
            }
            if (count != null && count > rule.limit()) {
                response.setStatus(429);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":429,\"msg\":\"操作过于频繁，请稍后再试\"}");
                return false;
            }
        } catch (RuntimeException ex) {
            log.warn("Redis限频检查失败，已放行本次请求: method={}, uri={}, error={}",
                    request.getMethod(), request.getRequestURI(), ex.getMessage());
        }
        return true;
    }

    private Rule matchRule(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        return rules.stream()
                .filter(rule -> rule.method().equalsIgnoreCase(method))
                .filter(rule -> PATH_MATCHER.match(rule.pattern(), uri))
                .findFirst()
                .orElse(null);
    }

    private String buildKey(HttpServletRequest request, Rule rule) {
        Object userId = request.getAttribute("userId");
        String subject = userId == null ? "ip:" + clientIp(request) : "user:" + userId;
        String pathKey = rule.pattern().replace("/", ":").replace("*", "x");
        return KEY_PREFIX + subject + ":" + request.getMethod() + pathKey;
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private record Rule(String method, String pattern, int limit, int windowSeconds) {
    }
}
