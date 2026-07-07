package com.yljn.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * 生产环境启动安全检查，避免演示配置误带上线。
 */
@Component
public class ProductionSafetyGuard implements ApplicationRunner {

    @Value("${yljn.jwt.secret:}")
    private String jwtSecret;

    @Value("${yljn.admin.username:admin}")
    private String adminUsername;

    @Value("${yljn.admin.password:admin123456}")
    private String adminPassword;

    @Value("${yljn.wechat.appid:}")
    private String wxAppid;

    @Value("${yljn.wechat.secret:}")
    private String wxSecret;

    @Value("${yljn.wechat.allow-demo-openid:false}")
    private boolean allowDemoOpenid;

    @Value("${yljn.payment.allow-test-recharge:false}")
    private boolean allowTestRecharge;

    private final Environment environment;

    public ProductionSafetyGuard(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isProdProfile()) {
            return;
        }
        if (!StringUtils.hasText(jwtSecret)
                || jwtSecret.contains("development")
                || jwtSecret.contains("change-in-production")
                || jwtSecret.length() < 32) {
            throw new IllegalStateException("生产环境必须配置高强度 yljn.jwt.secret");
        }
        if ("admin".equalsIgnoreCase(adminUsername) && "admin123456".equals(adminPassword)) {
            throw new IllegalStateException("生产环境禁止使用默认管理端账号密码");
        }
        if (isWechatPlaceholderConfig() || allowDemoOpenid) {
            throw new IllegalStateException("生产环境必须配置真实微信 appid/secret，并关闭 allow-demo-openid");
        }
        if (allowTestRecharge) {
            throw new IllegalStateException("生产环境必须关闭测试充值 yljn.payment.allow-test-recharge");
        }
    }

    private boolean isProdProfile() {
        return Arrays.stream(environment.getActiveProfiles())
                .anyMatch(profile -> profile != null && profile.toLowerCase().contains("prod"));
    }

    private boolean isWechatPlaceholderConfig() {
        return !StringUtils.hasText(wxAppid) || wxAppid.startsWith("wx_your_")
                || !StringUtils.hasText(wxSecret) || wxSecret.startsWith("your_");
    }
}
