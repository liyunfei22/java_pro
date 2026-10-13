package com.javapro.api.feign;

import com.javapro.api.dto.UserAuthInfoDTO;
import com.javapro.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 系统服务内部用户接口(Feign 客户端)。
 * <p>name 必须与系统服务的 spring.application.name 一致,
 * 经 Nacos 服务发现按名寻址 + 负载均衡。</p>
 */
@FeignClient(name = "java-system", contextId = "systemUserClient",
        path = "/inner/user", fallbackFactory = SystemUserClientFallbackFactory.class)
public interface SystemUserClient {

    /** 按用户名查询认证所需信息(密码密文/角色/权限) */
    @GetMapping("/auth-info")
    Result<UserAuthInfoDTO> getUserAuthInfo(@RequestParam("username") String username);
}
