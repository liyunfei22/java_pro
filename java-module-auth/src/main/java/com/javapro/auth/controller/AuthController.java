package com.javapro.auth.controller;

import com.javapro.auth.model.dto.LoginBody;
import com.javapro.auth.model.dto.RefreshBody;
import com.javapro.auth.model.vo.LoginResultVO;
import com.javapro.auth.model.vo.UserInfoVO;
import com.javapro.auth.service.AuthService;
import com.javapro.common.result.Result;
import com.javapro.framework.security.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口:登录、验证码、刷新令牌、登出、当前用户信息。
 * <p>单体模式:java-server 直接暴露;微服务模式:经网关路由到 java-auth 服务。</p>
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;

    @Operation(summary = "获取图形验证码", description = "返回验证码 ID 与 Base64 图片,2 分钟内一次性有效;关闭 security.captcha.enabled 后登录可跳过")
    @GetMapping("/captcha")
    public Result<CaptchaService.CaptchaVO> captcha() {
        return Result.ok(captchaService.generate());
    }

    @Operation(summary = "登录", description = "验证码 + 账号密码登录,返回 accessToken + refreshToken。种子账号:admin/admin123(超管)、demo/123456(只读)")
    @PostMapping("/login")
    public Result<LoginResultVO> login(@Valid @RequestBody LoginBody body) {
        return Result.ok(authService.login(body));
    }

    @Operation(summary = "刷新令牌", description = "accessToken 过期后用 refreshToken 换新,无需重新登录")
    @PostMapping("/refresh")
    public Result<LoginResultVO> refresh(@Valid @RequestBody RefreshBody body) {
        return Result.ok(authService.refresh(body.getRefreshToken()));
    }

    @Operation(summary = "登出", description = "删除 Redis 会话,当前 token 立即失效")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }

    @Operation(summary = "当前用户信息", description = "返回当前登录用户的角色与权限标识列表")
    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.ok(authService.getCurrentUserInfo());
    }
}
