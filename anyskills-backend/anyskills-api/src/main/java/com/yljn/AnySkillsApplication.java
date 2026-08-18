package com.yljn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 娱乐技能变现平台 - 启动类
 * @author Kiro
 */
@SpringBootApplication(scanBasePackages = {"com.yljn", "com.anyskills"})
@EnableScheduling
public class AnySkillsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnySkillsApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  娱乐技能变现平台启动成功！");
        System.out.println("  本机API文档: http://localhost:8080/doc.html");
        System.out.println("  真机API文档: http://192.168.0.37:8080/doc.html");
        System.out.println("========================================\n");
    }
}
