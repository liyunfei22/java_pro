package com.javapro.framework.security;

import com.javapro.common.constant.RedisKeyConstants;
import com.javapro.framework.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * 登录会话管理(基于 Redis)。
 *
 * <p>核心思路 —— "JWT 携带 uuid,会话存在 Redis":</p>
 * <ul>
 *   <li>登录成功:生成 uuid,LoginUser 以 JSON 写入 auth:token:{uuid},TTL = refreshToken 有效期</li>
 *   <li>请求鉴权:JWT 验签通过后必须能在 Redis 命中会话,否则视为已登出/被踢,返回 401</li>
 *   <li>登出/踢人:直接删除对应 key,旧 token 立即失效(弥补纯 JWT 无法主动失效的缺陷)</li>
 *   <li>强制下线:通过 auth:sessions:user:{userId} 集合定位某用户全部会话</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionManager {

    private final StringRedisTemplate redisTemplate;
    private final JwtProperties jwtProperties;

    public void create(LoginUser user, String sessionId) {
        Duration ttl = Duration.ofSeconds(jwtProperties.getRefreshExpireSeconds());
        redisTemplate.opsForValue().set(RedisKeyConstants.TOKEN_KEY + sessionId, JsonUtil.toJson(user), ttl);
        String sessionsKey = RedisKeyConstants.USER_SESSIONS_KEY + user.getUserId();
        redisTemplate.opsForSet().add(sessionsKey, sessionId);
        redisTemplate.expire(sessionsKey, ttl);
    }

    public LoginUser get(String sessionId) {
        String json = redisTemplate.opsForValue().get(RedisKeyConstants.TOKEN_KEY + sessionId);
        return json == null ? null : JsonUtil.toObject(json, LoginUser.class);
    }

    /** 刷新会话有效期(refresh token 换新 token 时调用) */
    public void refresh(String sessionId, Long userId) {
        Duration ttl = Duration.ofSeconds(jwtProperties.getRefreshExpireSeconds());
        redisTemplate.expire(RedisKeyConstants.TOKEN_KEY + sessionId, ttl);
        redisTemplate.expire(RedisKeyConstants.USER_SESSIONS_KEY + userId, ttl);
    }

    public void remove(String sessionId, Long userId) {
        redisTemplate.delete(RedisKeyConstants.TOKEN_KEY + sessionId);
        redisTemplate.opsForSet().remove(RedisKeyConstants.USER_SESSIONS_KEY + userId, sessionId);
    }

    /**
     * 强制下线某用户全部会话,返回踢出的会话数
     */
    public long kickAll(Long userId) {
        String sessionsKey = RedisKeyConstants.USER_SESSIONS_KEY + userId;
        Set<String> sessionIds = redisTemplate.opsForSet().members(sessionsKey);
        if (sessionIds == null || sessionIds.isEmpty()) {
            return 0;
        }
        List<String> tokenKeys = sessionIds.stream().map(RedisKeyConstants.TOKEN_KEY::concat).toList();
        redisTemplate.delete(tokenKeys);
        redisTemplate.delete(sessionsKey);
        log.info("强制下线用户 userId={},会话数={}", userId, tokenKeys.size());
        return tokenKeys.size();
    }
}
