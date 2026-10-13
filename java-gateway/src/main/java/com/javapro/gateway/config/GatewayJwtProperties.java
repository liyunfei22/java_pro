package com.javapro.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 网关侧 JWT 配置:密钥必须与 auth/system 服务一致(网关独立配置,
 * 生产中可下沉到 Nacos 配置中心统一下发)
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.jwt")
public class GatewayJwtProperties {

    private String secret = "java-pro-dev-jwt-secret-key-please-change-in-production";

    private long accessExpireSeconds = 7200;

    private long refreshExpireSeconds = 604800;
}
