package com.javapro.api.feign;

import com.javapro.api.dto.UserAuthInfoDTO;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 系统服务调用失败的降级工厂:记录失败原因并返回统一错误,
 * 避免故障沿调用链向上裸抛(服务雪崩的基础防护)
 */
@Slf4j
@Component
public class SystemUserClientFallbackFactory implements FallbackFactory<SystemUserClient> {

    @Override
    public SystemUserClient create(Throwable cause) {
        return username -> {
            log.error("调用系统服务获取用户认证信息失败: username={}, 原因: {}", username, cause.getMessage());
            return Result.fail(ErrorCode.INTERNAL_ERROR, "系统服务暂不可用,请稍后再试");
        };
    }
}
