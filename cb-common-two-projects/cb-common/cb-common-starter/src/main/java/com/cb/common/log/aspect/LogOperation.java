package com.cb.common.log.aspect;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 方法级日志开关 / 描述。可标注在 Controller 或 Service 方法上覆盖默认行为。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogOperation {

    /** 操作描述（仅用于日志可读）。 */
    String value() default "";

    /** 是否记录入参。 */
    boolean logArgs() default true;

    /** 是否记录返回值。 */
    boolean logResult() default true;

    /** 为 true 时跳过该方法的日志切面。 */
    boolean skip() default false;
}
