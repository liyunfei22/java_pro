package com.javapro.framework.security;

import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全上下文工具:从 SecurityContext 获取当前登录用户
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /** 获取当前登录用户,未登录抛出 401 业务异常 */
    public static LoginUser getLoginUser() {
        LoginUser user = getLoginUserOrNull();
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    public static LoginUser getLoginUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof UsernamePasswordAuthenticationToken token
                && token.getPrincipal() instanceof LoginUser user) {
            return user;
        }
        return null;
    }

    public static Long getUserIdOrNull() {
        LoginUser user = getLoginUserOrNull();
        return user == null ? null : user.getUserId();
    }

    /** 当前登录用户名,未登录返回 null(供自动填充等场景使用) */
    public static String getUsernameOrNull() {
        LoginUser user = getLoginUserOrNull();
        return user == null ? null : user.getUsername();
    }
}
