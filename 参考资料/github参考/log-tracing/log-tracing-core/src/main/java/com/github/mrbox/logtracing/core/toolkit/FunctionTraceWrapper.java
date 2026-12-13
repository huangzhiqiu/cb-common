package com.github.mrbox.logtracing.core.toolkit;

import com.github.mrbox.logtracing.core.util.TraceUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceCrossThread;

import java.util.function.Function;

/**
 *
 * Function接口的链路追踪包装器
 * 用于在异步环境中传递和保持追踪上下文
 *
 * @author Zwk
 */
@TraceCrossThread
public class FunctionTraceWrapper<T, R> implements Function<T, R> {
    /**
     * 被包装的原始Function对象
     */
    final Function<T, R> function;

    /**
     * 创建包装器时捕获的追踪ID
     */
    final String traceId;

    /**
     * 构造函数
     *
     * @param function 需要被包装的Function对象
     * @param traceId 当前线程的追踪ID
     */
    public FunctionTraceWrapper(Function<T, R> function, String traceId) {
        this.function = function;
        this.traceId = traceId;
    }

    /**
     * 从当前线程的MDC中获取追踪ID，并创建一个新的包装器实例
     *
     * @param function 需要被包装的Function对象
     * @return 包装后的FunctionTraceWrapper实例
     * @param <T> Function输入参数的类型
     * @param <R> Function返回值的类型
     */
    public static <T, R> FunctionTraceWrapper<T, R> of(Function<T, R> function) {
        // 避免重复包装
        if (function instanceof FunctionTraceWrapper) {
            return (FunctionTraceWrapper<T, R>) function;
        }
        return new FunctionTraceWrapper<>(function, TraceUtils.getOrGenerateMDCTraceId());
    }

    /**
     * 应用被包装的Function对象到给定的输入参数
     * <pre>
     * 1. 检查目标线程是否已有追踪ID，若有且与当前相同则直接执行
     * 2. 若目标线程没有追踪ID或与当前不同，则将当前追踪ID设置到目标线程的MDC中
     * 3. 执行完成后恢复MDC中的原有追踪ID（若存在）或清理追踪ID（若原来不存在）
     * </pre>
     * @param t 输入参数
     * @return 原始Function应用到输入参数后的结果
     */
    @Override
    public R apply(T t) {
        String existTraceId = TraceUtils.getMDCTraceId().orElse(null);
        if (traceId == null || traceId.equals(existTraceId)) {
            return this.function.apply(t);
        }

        TraceUtils.setMDCTraceId(traceId);
        try {
            return this.function.apply(t);
        } finally {
            if (existTraceId != null) {
                TraceUtils.setMDCTraceId(existTraceId);
            } else {
                TraceUtils.removeMDCTraceId(traceId);
            }
        }
    }
}
