package com.javapro.authservice.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 内部调用凭证:所有对系统服务 /inner/** 接口的调用携带共享密钥头,
 * 防止绕过网关直接访问内部接口(内部令牌仅在内网服务间持有)
 */
@Configuration
public class FeignInnerTokenConfig {

    @Bean
    public RequestInterceptor innerTokenInterceptor(
            @Value("${inner.token:inner-dev-secret-2026}") String innerToken) {
        return template -> template.header("X-Inner-Token", innerToken);
    }
}
