package com.javapro.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 验证码配置(application.yml 中 security.captcha 前缀)
 */
@Data
@ConfigurationProperties(prefix = "security.captcha")
public class CaptchaProperties {

    /** 是否开启登录验证码;关闭后登录无需携带验证码参数(便于自动化测试) */
    private boolean enabled = true;

    /** 验证码有效期(秒) */
    private long expireSeconds = 120;
}
