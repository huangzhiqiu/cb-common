package com.github.mrbox.logtracing.core.toolkit;

import com.github.mrbox.logtracing.core.util.TraceUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceCrossThread;

import java.util.concurrent.Callable;

/**
 *
 * Callable接口的链路追踪包装器
 * 用于在异步环境中传递和保持追踪上下文
 *
 * @author Zwk
 */
@TraceCrossThread
public class CallableTraceWrapper<V> implements Callable<V> {
    /**
     * 被包装的原始Callable对象
     */
    final Callable<V> callable;

    /**
     * 创建包装器时捕获的追踪ID
     */
    final String traceId;

    /**
     * 构造函数
     *
     * @param callable 需要被包装的Callable对象
     * @param traceId 当前线程的追踪ID
     */
    public CallableTraceWrapper(Callable<V> callable, String traceId) {
        this.callable = callable;
        this.traceId = traceId;
    }

    /**
     * 从当前线程的MDC中获取追踪ID，并创建一个新的包装器实例
     *
     * @param callable 需要被包装的Callable对象
     * @return 包装后的CallableTraceWrapper实例
     * @param <V> Callable返回值的类型
     */
    public static <V> CallableTraceWrapper<V> of(Callable<V> callable) {
        // 避免重复包装
        if (callable instanceof CallableTraceWrapper) {
            return (CallableTraceWrapper<V>) callable;
        }

        return new CallableTraceWrapper<>(callable, TraceUtils.getOrGenerateMDCTraceId());
    }

    /**
     * 执行被包装的Callable对象并获取结果
     * <pre>
     * 1. 检查目标线程是否已有追踪ID，若有且与当前相同则直接执行
     * 2. 若目标线程没有追踪ID或与当前不同，则将当前追踪ID设置到目标线程的MDC中
     * 3. 执行完成后恢复MDC中的原有追踪ID（若存在）或清理追踪ID（若原来不存在）
     * </pre>
     * @return 原始Callable执行后的返回值
     * @throws Exception 如果原始Callable执行过程中抛出异常
     */
    @Override
    public V call() throws Exception {
        String existTraceId = TraceUtils.getMDCTraceId().orElse(null);
        if (traceId == null || traceId.equals(existTraceId)) {
            return this.callable.call();
        }

        TraceUtils.setMDCTraceId(traceId);
        try {
            return this.callable.call();
        } finally {
            if (existTraceId != null) {
                TraceUtils.setMDCTraceId(existTraceId);
            } else {
                TraceUtils.removeMDCTraceId(traceId);
            }
        }
    }
}
