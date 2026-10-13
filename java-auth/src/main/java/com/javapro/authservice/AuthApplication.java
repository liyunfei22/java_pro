package com.javapro.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 认证服务启动入口。
 * <p>主类不在 com.javapro 根包下,必须显式扩大扫描范围,
 * 覆盖 module-auth 的控制器/服务与 framework 的基础设施;
 * Feign 客户端在 com.javapro.api 包下,由注解显式指定。</p>
 */
@SpringBootApplication(scanBasePackages = "com.javapro")
@EnableFeignClients(basePackages = "com.javapro.api")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
