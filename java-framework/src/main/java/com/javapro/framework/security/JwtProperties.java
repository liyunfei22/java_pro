package com.javapro.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置项(application.yml 中 security.jwt 前缀)
 */
@Data
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

    /** 签名密钥,HMAC-SHA256 要求至少 32 个字符,生产环境务必通过环境变量覆盖 */
    private String secret = "java-pro-dev-jwt-secret-key-please-change-in-production";

    /** accessToken 有效期(秒),默认 2 小时 */
    private long accessExpireSeconds = 7200;

    /** refreshToken 有效期(秒),默认 7 天,同时是 Redis 会话的过期时间 */
    private long refreshExpireSeconds = 604800;
}
