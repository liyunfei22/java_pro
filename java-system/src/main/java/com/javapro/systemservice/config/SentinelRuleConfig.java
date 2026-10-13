package com.javapro.systemservice.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel 流控规则(代码方式注册,启动即生效)。
 * <p>生产环境通常由 Sentinel 控制台/Nacos 数据源动态下发,这里用代码注册便于本地复现:
 * 资源 demo-qps 的 QPS 阈值为 1,超过即限流。</p>
 */
@Slf4j
@Configuration
public class SentinelRuleConfig {

    @PostConstruct
    public void initFlowRules() {
        FlowRule rule = new FlowRule();
        rule.setResource("demo-qps");
        rule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rule.setCount(1);
        List<FlowRule> rules = new ArrayList<>();
        rules.add(rule);
        FlowRuleManager.loadRules(rules);
        log.info("Sentinel 流控规则已注册: demo-qps QPS=1");
    }
}
