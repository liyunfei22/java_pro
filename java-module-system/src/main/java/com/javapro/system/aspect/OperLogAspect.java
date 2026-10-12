package com.javapro.system.aspect;

import com.javapro.common.annotation.OperLog;
import com.javapro.framework.security.LoginUser;
import com.javapro.framework.security.SecurityUtils;
import com.javapro.framework.util.JsonUtil;
import com.javapro.system.entity.SysOperLog;
import com.javapro.system.service.SysOperLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 操作日志切面:拦截 @OperLog 注解的方法,记录请求信息后异步落库。
 * <p>成功与失败都会记录;请求参数中的密码字段自动脱敏。</p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private static final int MAX_PARAM_LENGTH = 2000;

    private final SysOperLogService operLogService;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Throwable error = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            saveLog(joinPoint, operLog, startTime, error);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperLog operLog, long startTime, Throwable error) {
        try {
            SysOperLog logEntity = new SysOperLog();
            logEntity.setModule(operLog.module());
            logEntity.setDescription(operLog.description());
            logEntity.setCostMs(System.currentTimeMillis() - startTime);
            logEntity.setStatus(error == null ? 0 : 1);
            logEntity.setOperParam(buildArgsJson(joinPoint.getArgs()));

            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                HttpServletRequest request = attributes.getRequest();
                logEntity.setRequestMethod(request.getMethod());
                logEntity.setRequestUri(request.getRequestURI());
                logEntity.setOperIp(resolveIp(request));
            }
            LoginUser user = SecurityUtils.getLoginUserOrNull();
            if (user != null) {
                logEntity.setOperName(user.getUsername());
            }
            if (error != null) {
                String message = error.getMessage();
                logEntity.setErrorMsg(message != null && message.length() > MAX_PARAM_LENGTH
                        ? message.substring(0, MAX_PARAM_LENGTH) : message);
            }
            operLogService.saveLog(logEntity);
        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
    }

    /**
     * 序列化请求参数并对敏感字段脱敏(password 等字段替换为 ******)
     */
    private String buildArgsJson(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        List<Object> sanitized = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null || isExcluded(arg)) {
                continue;
            }
            try {
                Object converted = JsonUtil.toObject(JsonUtil.toJson(arg), Object.class);
                maskSensitive(converted);
                sanitized.add(converted);
            } catch (Exception e) {
                sanitized.add(arg.getClass().getSimpleName());
            }
        }
        if (sanitized.isEmpty()) {
            return null;
        }
        String json = JsonUtil.toJson(sanitized);
        return json.length() > MAX_PARAM_LENGTH ? json.substring(0, MAX_PARAM_LENGTH) : json;
    }

    private boolean isExcluded(Object arg) {
        return arg instanceof HttpServletRequest
                || arg instanceof HttpServletResponse
                || arg instanceof BindingResult
                || arg instanceof MultipartFile;
    }

    @SuppressWarnings("unchecked")
    private void maskSensitive(Object value) {
        if (value instanceof Map<?, ?> rawMap) {
            Map<Object, Object> map = (Map<Object, Object>) rawMap;
            map.forEach((key, val) -> {
                if (key != null && key.toString().toLowerCase().contains("password")) {
                    map.put(key, "******");
                } else {
                    maskSensitive(val);
                }
            });
        } else if (value instanceof List<?> list) {
            list.forEach(this::maskSensitive);
        }
    }

    /** 优先取反向代理传递的真实 IP */
    private String resolveIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
            int index = ip.indexOf(',');
            return index > 0 ? ip.substring(0, index).trim() : ip.trim();
        }
        return request.getRemoteAddr();
    }
}
