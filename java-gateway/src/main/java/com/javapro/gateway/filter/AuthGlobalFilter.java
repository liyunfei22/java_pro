package com.javapro.gateway.filter;

import com.javapro.common.constant.Constants;
import com.javapro.common.constant.RedisKeyConstants;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.Result;
import com.javapro.gateway.config.GatewayJwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * 网关统一鉴权过滤器(粗粒度):
 * <ol>
 *   <li>白名单路径直接放行(验证码/登录/刷新/文档)</li>
 *   <li>解析 accessToken 验签,并确认 Redis 会话仍存活(登出/被踢即时失效)</li>
 *   <li>把用户标识写入请求头透传给下游服务(X-User-Id / X-Username / X-Admin / X-Session-Id)</li>
 * </ol>
 * 细粒度按钮权限仍由 system 服务内的 @PreAuthorize 完成 —— 网关管"登录了吗",服务管"有没有权限"。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    /** 与下游服务约定的透传头 */
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USERNAME = "X-Username";
    public static final String HEADER_ADMIN = "X-Admin";
    public static final String HEADER_SESSION_ID = "X-Session-Id";

    private final GatewayJwtProperties properties;
    private final ReactiveStringRedisTemplate redisTemplate;

    private SecretKey secretKey;

    @PostConstruct
    void init() {
        byte[] keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("security.jwt.secret 长度不足: HMAC-SHA256 至少需要 32 字符");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        String token = resolveToken(exchange.getRequest().getHeaders());
        if (!StringUtils.hasText(token)) {
            return reject(exchange, ErrorCode.UNAUTHORIZED);
        }

        try {
            Claims claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
            if (!Constants.TOKEN_TYPE_ACCESS.equals(claims.get(Constants.JWT_CLAIM_TYPE, String.class))) {
                return reject(exchange, ErrorCode.TOKEN_INVALID);
            }
            String sessionId = claims.getId();
            return redisTemplate.opsForValue()
                    .get(RedisKeyConstants.TOKEN_KEY + sessionId)
                    .flatMap(json -> {
                        var mutated = exchange.mutate()
                                .request(builder -> builder
                                        .headers(headers -> {
                                            headers.set(HEADER_USER_ID, claims.getSubject());
                                            headers.set(HEADER_SESSION_ID, sessionId);
                                            setIfPresent(headers, HEADER_USERNAME, extractField(json, "username"));
                                            setIfPresent(headers, HEADER_ADMIN, extractField(json, "admin"));
                                        }))
                                .build();
                        return chain.filter(mutated);
                    })
                    .switchIfEmpty(reject(exchange, ErrorCode.TOKEN_INVALID));
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("网关 JWT 解析失败: {}", e.getMessage());
            return reject(exchange, ErrorCode.TOKEN_INVALID);
        }
    }

    private boolean isWhitelisted(String path) {
        return path.startsWith("/auth/captcha")
                || path.equals("/auth/login")
                || path.equals("/auth/refresh")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/webjars/")
                || path.startsWith("/actuator/")
                || path.equals("/error");
    }

    private String resolveToken(HttpHeaders headers) {
        String bearer = headers.getFirst(Constants.AUTH_HEADER);
        if (StringUtils.hasText(bearer) && bearer.startsWith(Constants.BEARER_PREFIX)) {
            return bearer.substring(Constants.BEARER_PREFIX.length());
        }
        return null;
    }

    /** 从会话 JSON 中取顶层字段(网关只做浅解析,不反序列化整个 LoginUser) */
    private String extractField(String json, String field) {
        try {
            com.fasterxml.jackson.databind.JsonNode node =
                    new com.fasterxml.jackson.databind.ObjectMapper().readTree(json);
            return node.has(field) ? node.get(field).asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void setIfPresent(HttpHeaders headers, String name, String value) {
        if (StringUtils.hasText(value)) {
            headers.set(name, value);
        }
    }

    private Mono<Void> reject(ServerWebExchange exchange, ErrorCode errorCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = toBytes(Result.fail(errorCode));
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }

    private byte[] toBytes(Result<Void> result) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsBytes(result);
        } catch (Exception e) {
            return ("{\"code\":401,\"msg\":\"" + result.getMsg() + "\",\"data\":null}").getBytes(StandardCharsets.UTF_8);
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
