package com.example.tutormall.common.aspect;

import com.example.tutormall.common.annotation.RateLimit;
import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.common.utils.WebUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * 限流切面
 * <p>用 Lua 保证「自增 + 设过期」两步原子执行；固定窗口按秒级时间片划分，
 * 窗口 key 自带时间戳，过期即自然清理，不需要额外任务。</p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> SCRIPT = buildScript();

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String identity;
        if (rateLimit.byIp()) {
            identity = WebUtils.getClientIp();
        } else {
            Long userId = SecurityUtils.getUserIdOrNull();
            identity = userId == null ? WebUtils.getClientIp() : String.valueOf(userId);
        }

        // 固定窗口：按分钟切片，窗口 key 到期自动删除
        String window = LocalDateTime.now().format(MINUTE);
        String key = String.format(RedisKeyConstant.RATE_LIMIT, rateLimit.key(), identity, window);

        Long allowed;
        try {
            allowed = stringRedisTemplate.execute(SCRIPT,
                    Collections.singletonList(key),
                    String.valueOf(rateLimit.limit()),
                    String.valueOf(rateLimit.seconds()));
        } catch (Exception e) {
            // 限流组件异常时放行，避免 Redis 故障导致全站不可用
            log.warn("限流脚本执行失败，本次放行：{}", e.getMessage());
            return joinPoint.proceed();
        }

        if (allowed == null || allowed == 0L) {
            log.debug("限流触发：key={}，limit={}/{}s", key, rateLimit.limit(), rateLimit.seconds());
            throw new BizException(ResultCode.RATE_LIMITED, rateLimit.message());
        }
        return joinPoint.proceed();
    }

    private static DefaultRedisScript<Long> buildScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new org.springframework.scripting.support.ResourceScriptSource(
                new ClassPathResource("lua/rate_limit.lua")));
        script.setResultType(Long.class);
        return script;
    }
}
