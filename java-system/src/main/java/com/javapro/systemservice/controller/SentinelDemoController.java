package com.javapro.systemservice.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.javapro.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sentinel 限流演示:对资源 demo-qps 配置了 QPS=1 的流控规则(见 SentinelRuleConfig),
 * 快速连续调用时第二个请求会被限流并走 blockHandler。
 */
@Tag(name = "Sentinel 演示")
@RestController
@RequestMapping("/system/demo")
public class SentinelDemoController {

    @Operation(summary = "限流演示接口(QPS=1)", description = "连续快速请求可观察限流效果;规则可在 Sentinel 控制台动态调整")
    @GetMapping("/sentinel")
    @SentinelResource(value = "demo-qps", blockHandler = "blockedHandler")
    public Result<String> sentinelDemo() {
        return Result.ok("请求成功: " + System.currentTimeMillis());
    }

    /** 限流/熔断后的降级响应:保持与全局响应结构一致 */
    public Result<String> blockedHandler(BlockException e) {
        return Result.fail(429, "请求过于频繁,已被限流,请稍后再试");
    }
}
