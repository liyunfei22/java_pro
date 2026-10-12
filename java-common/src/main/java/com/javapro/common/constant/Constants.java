package com.javapro.common.constant;

/**
 * 系统通用常量
 */
public final class Constants {

    private Constants() {
    }

    /* ---------- HTTP / JWT ---------- */
    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    /** JWT 载荷中区分 token 类型的 claim 名 */
    public static final String JWT_CLAIM_TYPE = "type";
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    /* ---------- RBAC ---------- */
    /** 超级管理员角色标识,拥有全部权限 */
    public static final String SUPER_ADMIN_ROLE_KEY = "admin";

    /* ---------- 状态 ---------- */
    public static final String STATUS_NORMAL = "0";
    public static final String STATUS_DISABLED = "1";

    /** 默认登录密码(新建用户未指定密码时使用) */
    public static final String DEFAULT_PASSWORD = "123456";
}
