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
 * Controller 层日志切面：记录入参 / 出参 / 异常 / 耗时。
 *
 * <p>切点：所有 {@code @RestController}/{@code @Controller} 方法，或显式标注 {@link LogOperation} 的方法。
 * 该类不使用 {@code @Component}，由自动配置以 {@code @Bean} 注册，避免依赖宿主组件扫描。</p>
 */
@Aspect
public class ControllerLogAspect {

    private static final Logger log = LoggerFactory.getLogger("CONTROLLER_LOG");
    private static final int MAX_LENGTH = 2000;

    @Around("@within(org.springframework.web.bind.annotation.RestController) "
            + "|| @within(org.springframework.stereotype.Controller) "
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
            log.info("[CTRL] {} 入参={}", target, LogFormatters.args(pjp.getArgs(), MAX_LENGTH));
        }

        Object result;
        try {
            result = pjp.proceed();
        } catch (Throwable ex) {
            long cost = System.currentTimeMillis() - start;
            log.error("[CTRL] {} 异常 cost={}ms ex={}: {}",
                    target, cost, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }

        long cost = System.currentTimeMillis() - start;
        if (logResult) {
            log.info("[CTRL] {} 出参={} cost={}ms",
                    target, LogFormatters.result(result, MAX_LENGTH), cost);
        } else {
            log.info("[CTRL] {} cost={}ms", target, cost);
        }
        return result;
    }
}
