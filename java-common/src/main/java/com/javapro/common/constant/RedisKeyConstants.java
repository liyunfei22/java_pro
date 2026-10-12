package com.javapro.common.constant;

/**
 * Redis Key 统一管理。
 * <p>命名规范:{业务域}:{对象}:{唯一标识},禁止在业务代码中裸拼字符串 key。</p>
 */
public final class RedisKeyConstants {

    private RedisKeyConstants() {
    }

    /** 登录会话:auth:token:{uuid} → LoginUser(JSON) */
    public static final String TOKEN_KEY = "auth:token:";

    /** 用户活跃会话集合:auth:sessions:user:{userId} → Set<uuid>,用于强制下线 */
    public static final String USER_SESSIONS_KEY = "auth:sessions:user:";

    /** 图形验证码:auth:captcha:{uuid} → 验证码文本,一次性消费 */
    public static final String CAPTCHA_KEY = "auth:captcha:";

    /** 字典缓存(通过 Spring Cache 的 cache name 使用) */
    public static final String DICT_CACHE = "dict";

    /** 防重复提交分布式锁:lock:repeat:{身份}:{方法}:{URI} */
    public static final String REPEAT_SUBMIT_LOCK = "lock:repeat:";
}
