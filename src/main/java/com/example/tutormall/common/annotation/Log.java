package com.example.tutormall.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在需要留痕的接口方法上
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {

    /** 模块名，如「老师审核」 */
    String module();

    /** 操作名，如「通过入驻申请」 */
    String operation();

    /** 是否记录请求参数（默认记录，密码等敏感字段会被脱敏） */
    boolean saveParam() default true;
}
