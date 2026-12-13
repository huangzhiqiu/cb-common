package com.github.mrbox.logtracing.core.toolkit;

import com.github.mrbox.logtracing.core.util.TraceUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceCrossThread;

import java.util.function.Consumer;

/**
 *
 * Consumer接口的链路追踪包装器
 * 用于在异步环境中传递和保持追踪上下文
 *
 * @author Zwk
 */
@TraceCrossThread
public class ConsumerTraceWrapper<V> implements Consumer<V> {
    /**
     * 被包装的原始Consumer对象
     */
    final Consumer<V> consumer;

    /**
     * 创建包装器时捕获的追踪ID
     */
    final String traceId;

    /**
     * 构造函数
     *
     * @param consumer 需要被包装的Consumer对象
     * @param traceId 当前线程的追踪ID
     */
    public ConsumerTraceWrapper(Consumer<V> consumer, String traceId) {
        this.consumer = consumer;
        this.traceId = traceId;
    }

    /**
     * 从当前线程的MDC中获取追踪ID，并创建一个新的包装器实例
     *
     * @param consumer 需要被包装的Consumer对象
     * @return 包装后的ConsumerTraceWrapper实例
     * @param <V> Consumer输入参数的类型
     */
    public static <V> ConsumerTraceWrapper<V> of(Consumer<V> consumer) {
        // 避免重复包装
        if (consumer instanceof ConsumerTraceWrapper) {
            return (ConsumerTraceWrapper<V>) consumer;
        }
        return new ConsumerTraceWrapper<>(consumer, TraceUtils.getOrGenerateMDCTraceId());
    }


    /**
     * 将被包装的Consumer应用到给定的输入参数
     * <pre>
     * 1. 检查目标线程是否已有追踪ID，若有且与当前相同则直接执行
     * 2. 若目标线程没有追踪ID或与当前不同，则将当前追踪ID设置到目标线程的MDC中
     * 3. 执行完成后恢复MDC中的原有追踪ID（若存在）或清理追踪ID（若原来不存在）
     * </pre>
     * @param v 输入参数
     */
    @Override
    public void accept(V v) {
        String existTraceId = TraceUtils.getMDCTraceId().orElse(null);
        if (traceId == null || traceId.equals(existTraceId)) {
            this.consumer.accept(v);
            return;
        }

        TraceUtils.setMDCTraceId(traceId);
        try {
            this.consumer.accept(v);
        } finally {
            if (existTraceId != null) {
                TraceUtils.setMDCTraceId(existTraceId);
            } else {
                TraceUtils.removeMDCTraceId(traceId);
            }
        }
    }
}
