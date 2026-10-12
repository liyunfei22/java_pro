package com.javapro.framework.security;

import com.javapro.common.constant.RedisKeyConstants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.framework.util.CaptchaUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.UUID;

/**
 * 图形验证码服务:生成(存 Redis,2 分钟一次性)与校验。
 */
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private final StringRedisTemplate redisTemplate;
    private final CaptchaProperties properties;

    /**
     * 生成验证码:答案存入 Redis,返回验证码 ID 与图片 Base64
     */
    public CaptchaVO generate() {
        CaptchaUtil.CaptchaImage image = CaptchaUtil.generate(120, 40);
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(RedisKeyConstants.CAPTCHA_KEY + captchaId, image.code(),
                Duration.ofSeconds(properties.getExpireSeconds()));
        return new CaptchaVO(captchaId, "data:image/png;base64," + image.base64Image());
    }

    /**
     * 校验验证码:一次性消费(无论对错都删除),忽略大小写。
     * 配置关闭时直接放行。
     */
    public void verify(String captchaId, String inputCode) {
        if (!properties.isEnabled()) {
            return;
        }
        String code = null;
        if (StringUtils.hasText(captchaId)) {
            String cacheKey = RedisKeyConstants.CAPTCHA_KEY + captchaId;
            code = redisTemplate.opsForValue().get(cacheKey);
            redisTemplate.delete(cacheKey);
        }
        if (code == null || !StringUtils.hasText(inputCode) || !code.equalsIgnoreCase(inputCode)) {
            throw new BusinessException(ErrorCode.CAPTCHA_ERROR);
        }
    }

    /**
     * 前端渲染用验证码响应
     */
    public record CaptchaVO(String captchaId, String image) {
    }
}
