package com.javapro.systemservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 系统管理服务启动入口:复用 java-module-system 全部业务能力,
 * 另提供 /inner/** 内部接口供认证服务 Feign 调用。
 * <p>主类不在 com.javapro 根包下,必须显式扩大扫描范围,
 * 否则 framework 的基础设施与 module-system 的业务 Bean 都不会装配。</p>
 */
@SpringBootApplication(scanBasePackages = "com.javapro")
public class SystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
    }
}
