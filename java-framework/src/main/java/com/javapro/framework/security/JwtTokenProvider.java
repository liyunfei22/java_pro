package com.javapro.framework.security;

import com.javapro.common.constant.Constants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 签发与解析(双 token 机制)。
 * <p>设计要点:JWT 载荷中只放最小信息(userId + 会话 uuid + 类型),
 * 权限等敏感数据存在 Redis 会话中,由过滤器每次请求时加载 ——
 * 这样令牌本身泄露也不会暴露权限明细,且支持"登出/踢人即时失效"。</p>
 */
@Component
public class JwtTokenProvider {

    private final JwtProperties properties;
    private final SecretKey secretKey;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        byte[] keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("security.jwt.secret 长度不足: HMAC-SHA256 至少需要 32 字符");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String createAccessToken(Long userId, String sessionId) {
        return createToken(userId, sessionId, Constants.TOKEN_TYPE_ACCESS, properties.getAccessExpireSeconds());
    }

    public String createRefreshToken(Long userId, String sessionId) {
        return createToken(userId, sessionId, Constants.TOKEN_TYPE_REFRESH, properties.getRefreshExpireSeconds());
    }

    private String createToken(Long userId, String sessionId, String tokenType, long expireSeconds) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .id(sessionId)
                .claim(Constants.JWT_CLAIM_TYPE, tokenType)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expireSeconds * 1000))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 解析并验签 token,失败(过期/篡改/格式错误)抛出 JwtException / IllegalArgumentException
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isAccessToken(Claims claims) {
        return Constants.TOKEN_TYPE_ACCESS.equals(claims.get(Constants.JWT_CLAIM_TYPE, String.class));
    }

    public boolean isRefreshToken(Claims claims) {
        return Constants.TOKEN_TYPE_REFRESH.equals(claims.get(Constants.JWT_CLAIM_TYPE, String.class));
    }

    public long getAccessExpireSeconds() {
        return properties.getAccessExpireSeconds();
    }
}
