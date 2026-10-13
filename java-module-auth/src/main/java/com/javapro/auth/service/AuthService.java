package com.javapro.auth.service;

import com.javapro.auth.model.dto.LoginBody;
import com.javapro.auth.model.vo.LoginResultVO;
import com.javapro.auth.model.vo.UserInfoVO;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.framework.security.CaptchaService;
import com.javapro.framework.security.JwtTokenProvider;
import com.javapro.framework.security.LoginUser;
import com.javapro.framework.security.SecurityUtils;
import com.javapro.framework.security.SessionManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 认证服务:登录(双 token + 验证码)、刷新令牌、登出、当前用户信息。
 * <p>微服务部署时 UserDetailsService 由 java-auth 服务以 Feign 实现(查系统服务);
 * 单体部署时由 java-module-system 提供 DB 直查实现 —— 同一份认证逻辑复用。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String LOGIN_METRIC = "auth_login_total";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final SessionManager sessionManager;
    private final CaptchaService captchaService;
    private final MeterRegistry meterRegistry;

    /**
     * 登录:验证码校验 → 用户名密码认证 → 签发 accessToken(短期) + refreshToken(长期),
     * 并把用户身份与权限写入 Redis 会话
     */
    public LoginResultVO login(LoginBody body) {
        captchaService.verify(body.getCaptchaId(), body.getCaptchaCode());
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(body.getUsername(), body.getPassword());
        try {
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            LoginUser user = (LoginUser) authentication.getPrincipal();
            user.eraseCredentials();

            String sessionId = UUID.randomUUID().toString().replace("-", "");
            sessionManager.create(user, sessionId);
            meterRegistry.counter(LOGIN_METRIC, "result", "success").increment();
            log.info("用户登录成功: {}, 会话: {}", user.getUsername(), sessionId);
            return buildResult(user.getUserId(), sessionId);
        } catch (DisabledException | LockedException | CredentialsExpiredException e) {
            meterRegistry.counter(LOGIN_METRIC, "result", "disabled").increment();
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED, e.getMessage());
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            // 不区分"账号不存在"与"密码错误",避免账号枚举
            meterRegistry.counter(LOGIN_METRIC, "result", "bad_credentials").increment();
            throw new BusinessException(ErrorCode.ACCOUNT_PASSWORD_ERROR);
        } catch (AuthenticationException e) {
            meterRegistry.counter(LOGIN_METRIC, "result", "error").increment();
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "认证失败:" + e.getMessage());
        }
    }

    /**
     * 刷新令牌:refreshToken 有效且 Redis 会话仍存在时,重签 accessToken 与 refreshToken
     */
    public LoginResultVO refresh(String refreshToken) {
        Claims claims;
        try {
            claims = jwtTokenProvider.parse(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
        if (!jwtTokenProvider.isRefreshToken(claims)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID, "令牌类型错误");
        }
        LoginUser user = sessionManager.get(claims.getId());
        if (user == null) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID, "会话已失效,请重新登录");
        }
        sessionManager.refresh(claims.getId(), user.getUserId());
        return buildResult(user.getUserId(), claims.getId());
    }

    /**
     * 登出:删除 Redis 会话,旧 token 立即失效
     */
    public void logout() {
        LoginUser user = SecurityUtils.getLoginUser();
        if (user.getSessionId() != null) {
            sessionManager.remove(user.getSessionId(), user.getUserId());
        }
        log.info("用户登出: {}", user.getUsername());
    }

    public UserInfoVO getCurrentUserInfo() {
        LoginUser user = SecurityUtils.getLoginUser();
        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setDeptId(user.getDeptId());
        vo.setAdmin(user.isAdmin());
        vo.setRoles(user.getRoleKeys());
        vo.setPermissions(user.getPermissions());
        return vo;
    }

    private LoginResultVO buildResult(Long userId, String sessionId) {
        return LoginResultVO.builder()
                .accessToken(jwtTokenProvider.createAccessToken(userId, sessionId))
                .refreshToken(jwtTokenProvider.createRefreshToken(userId, sessionId))
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessExpireSeconds())
                .build();
    }
}
