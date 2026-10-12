package com.javapro.framework.aspect;

import com.javapro.common.annotation.RepeatSubmit;
import com.javapro.common.constant.RedisKeyConstants;
import com.javapro.common.exception.BusinessException;
import com.javapro.common.result.ErrorCode;
import com.javapro.framework.security.LoginUser;
import com.javapro.framework.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

/**
 * 防重复提交切面(Redisson 分布式锁实现)。
 * <p>同一用户(未登录则按 IP)在 interval 秒内对同一"方法+URI"的重复请求直接拒绝;
 * 分布式锁 key 在 Redis 中全局生效,天然支持将来多实例部署。</p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RepeatSubmitAspect {

    private final RedissonClient redissonClient;

    @Around("@annotation(repeatSubmit)")
    public Object around(ProceedingJoinPoint joinPoint, RepeatSubmit repeatSubmit) throws Throwable {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();

        LoginUser user = SecurityUtils.getLoginUserOrNull();
        String identity = user != null ? "user-" + user.getUserId() : "ip-" + request.getRemoteAddr();
        String lockKey = RedisKeyConstants.REPEAT_SUBMIT_LOCK + identity + ":"
                + request.getMethod() + ":" + request.getRequestURI();

        RLock lock = redissonClient.getLock(lockKey);
        // waitTime=0:抢不到立刻失败(说明 interval 内已有同 key 请求);
        // leaseTime=interval:业务成功后不主动释放锁,由 Redisson 自动到期,期间重复提交被拒
        boolean acquired = lock.tryLock(0, repeatSubmit.interval(), TimeUnit.SECONDS);
        if (!acquired) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, repeatSubmit.message());
        }
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            // 业务失败立即释放锁,允许用户马上重试
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            throw e;
        }
    }
}
