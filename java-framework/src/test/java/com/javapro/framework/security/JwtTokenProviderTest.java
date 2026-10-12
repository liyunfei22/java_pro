package com.javapro.framework.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JWT 签发与解析单元测试(纯内存,无外部依赖)
 */
class JwtTokenProviderTest {

    private JwtProperties properties;
    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        properties = new JwtProperties();
        properties.setSecret("unit-test-secret-key-0123456789-qrstuvwxyz");
        provider = new JwtTokenProvider(properties);
    }

    @Test
    @DisplayName("签发并解析 accessToken:载荷包含 userId、会话ID与类型")
    void createAndParseAccessToken() {
        String token = provider.createAccessToken(100L, "session-abc");

        Claims claims = provider.parse(token);
        assertEquals("100", claims.getSubject());
        assertEquals("session-abc", claims.getId());
        assertTrue(provider.isAccessToken(claims));
        assertFalse(provider.isRefreshToken(claims));
    }

    @Test
    @DisplayName("refreshToken 类型标识正确")
    void refreshTokenType() {
        Claims claims = provider.parse(provider.createRefreshToken(1L, "s1"));
        assertTrue(provider.isRefreshToken(claims));
        assertFalse(provider.isAccessToken(claims));
    }

    @Test
    @DisplayName("过期 token 解析抛出 ExpiredJwtException")
    void expiredTokenRejected() {
        properties.setAccessExpireSeconds(-10);
        String token = provider.createAccessToken(1L, "s");
        assertThrows(ExpiredJwtException.class, () -> provider.parse(token));
    }

    @Test
    @DisplayName("密钥不同验签失败")
    void tamperedSignatureRejected() {
        String token = provider.createAccessToken(1L, "s");
        JwtProperties other = new JwtProperties();
        other.setSecret("another-secret-key-9876543210-abcdefghijk");
        JwtTokenProvider otherProvider = new JwtTokenProvider(other);
        assertThrows(JwtException.class, () -> otherProvider.parse(token));
    }

    @Test
    @DisplayName("密钥不足 32 字符启动即失败(快速失败)")
    void tooShortSecretRejected() {
        JwtProperties bad = new JwtProperties();
        bad.setSecret("short");
        assertThrows(IllegalStateException.class, () -> new JwtTokenProvider(bad));
    }
}
