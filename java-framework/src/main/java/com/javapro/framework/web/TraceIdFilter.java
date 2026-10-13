package com.javapro.framework.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * 链路追踪过滤器:为每个请求生成(或接收上游传入的)traceId,
 * 写入 MDC 供日志模式打印,并回写到响应头便于前端/网关关联排障。
 * <p>与 Micrometer Tracing 共存:先兜底写入一个 traceId 保证日志必有标识,
 * 若链路追踪组件随后写入分布式 traceId(MDC 同 key)则以其为准;
 * 响应头先写入兜底值(防止响应提前提交),结束时再用最终值覆盖。
 * MDC 上下文经 MdcTaskDecorator 传递到 @Async 异步线程。</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TraceIdFilter.class);

    public static final String TRACE_HEADER = "X-Trace-Id";
    public static final String MDC_TRACE_KEY = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String incoming = request.getHeader(TRACE_HEADER);
        String fallbackTraceId = StringUtils.hasText(incoming)
                ? incoming
                : UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        // 尽早写入响应头:即使后续响应被提前提交也能返回链路标识
        response.setHeader(TRACE_HEADER, fallbackTraceId);
        MDC.put(MDC_TRACE_KEY, fallbackTraceId);
        if (log.isDebugEnabled()) {
            log.debug("TraceIdFilter: path={}, traceId={}", request.getRequestURI(), fallbackTraceId);
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            // 取最终值:可能已被分布式追踪组件覆盖为真实 traceId
            String finalTraceId = MDC.get(MDC_TRACE_KEY);
            if (StringUtils.hasText(finalTraceId)) {
                response.setHeader(TRACE_HEADER, finalTraceId);
            }
            MDC.remove(MDC_TRACE_KEY);
        }
    }
}
