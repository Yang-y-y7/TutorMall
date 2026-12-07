package com.example.tutormall.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流：基于 Redis + Lua 的固定窗口计数
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /** 业务标识，用于拼接 Redis key */
    String key();

    /** 窗口内允许的次数 */
    int limit() default 20;

    /** 窗口长度（秒） */
    int seconds() default 60;

    /** 是否按 IP 限流（未登录接口用），默认按用户 */
    boolean byIp() default false;

    /** 触发限流时的提示 */
    String message() default "操作过于频繁，请稍后再试";
}
