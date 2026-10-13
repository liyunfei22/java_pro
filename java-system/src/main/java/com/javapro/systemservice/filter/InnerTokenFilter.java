package com.javapro.systemservice.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javapro.common.result.ErrorCode;
import com.javapro.common.result.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * 内部接口保护过滤器:/inner/** 仅接受携带共享密钥(X-Inner-Token)的服务间调用。
 * <p>网关不路由内部路径,这里是第二道防线 —— 即使端口暴露,外部也无法直接调用。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InnerTokenFilter extends OncePerRequestFilter {

    private static final String INNER_PATH_PREFIX = "/inner/";
    private static final String INNER_TOKEN_HEADER = "X-Inner-Token";

    @Value("${inner.token:inner-dev-secret-2026}")
    private String innerToken;

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.startsWith(INNER_PATH_PREFIX)) {
            String provided = request.getHeader(INNER_TOKEN_HEADER);
            if (!StringUtils.hasText(provided) || !innerToken.equals(provided)) {
                log.warn("拒绝未授权的内部接口访问: {} {}", request.getMethod(), path);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                try (PrintWriter writer = response.getWriter()) {
                    writer.write(objectMapper.writeValueAsString(Result.fail(ErrorCode.FORBIDDEN, "内部接口禁止访问")));
                    writer.flush();
                }
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
