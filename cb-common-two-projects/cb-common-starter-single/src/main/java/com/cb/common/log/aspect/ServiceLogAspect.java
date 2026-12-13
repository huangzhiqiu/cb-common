package com.cb.common.log.aspect;

import com.cb.common.log.support.LogFormatters;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * Service 层日志切面：记录方法入参 / 出参 / 异常 / 耗时。
 *
 * <p>切点：所有 {@code @Service} 类方法，或显式标注 {@link LogOperation} 的方法。
 * Service 被 Controller 调用时 MDC 已存在，直接复用 traceId，不重复生成。</p>
 */
@Aspect
public class ServiceLogAspect {

    private static final Logger log = LoggerFactory.getLogger("SERVICE_LOG");
    private static final int MAX_LENGTH = 2000;

    @Around("@within(org.springframework.stereotype.Service) "
            + "|| @annotation(com.cb.common.log.aspect.LogOperation)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        LogOperation operation = method.getAnnotation(LogOperation.class);
        if (operation != null && operation.skip()) {
            return pjp.proceed();
        }

        String target = signature.getDeclaringType().getSimpleName() + "#" + method.getName();
        boolean logArgs = operation == null || operation.logArgs();
        boolean logResult = operation == null || operation.logResult();

        long start = System.currentTimeMillis();
        if (logArgs) {
            log.info("[SVC] {} 入参={}", target, LogFormatters.args(pjp.getArgs(), MAX_LENGTH));
        }

        Object result;
        try {
            result = pjp.proceed();
        } catch (Throwable ex) {
            long cost = System.currentTimeMillis() - start;
            log.error("[SVC] {} 异常 cost={}ms ex={}: {}",
                    target, cost, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }

        long cost = System.currentTimeMillis() - start;
        if (logResult) {
            log.info("[SVC] {} 出参={} cost={}ms",
                    target, LogFormatters.result(result, MAX_LENGTH), cost);
        } else {
            log.info("[SVC] {} cost={}ms", target, cost);
        }
        return result;
    }
}
