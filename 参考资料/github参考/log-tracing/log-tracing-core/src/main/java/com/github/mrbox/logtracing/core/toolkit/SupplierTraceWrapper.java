package com.github.mrbox.logtracing.core.toolkit;

import com.github.mrbox.logtracing.core.util.TraceUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceCrossThread;

import java.util.function.Supplier;

/**
 *
 * Supplier接口的链路追踪包装器
 * 用于在异步环境中传递和保持追踪上下文
 *
 * @author Zwk
 */
@TraceCrossThread
public class SupplierTraceWrapper<V> implements Supplier<V> {
    /**
     * 被包装的原始Supplier对象
     */
    final Supplier<V> supplier;

    /**
     * 创建包装器时捕获的追踪ID
     */
    final String traceId;

    /**
     * 构造函数
     *
     * @param supplier 需要被包装的Supplier对象
     * @param traceId 当前线程的追踪ID
     */
    public SupplierTraceWrapper(Supplier<V> supplier, String traceId) {
        this.supplier = supplier;
        this.traceId = traceId;
    }

    /**
     * 创建一个 SupplierTraceWrapper 实例
     * 如果传入的 supplier 已经是 SupplierTraceWrapper 的实例，则直接返回，避免重复包装
     * 否则，从 MDC 中获取 traceId，并使用该 traceId 包装 supplier
     *
     * @param supplier 要包装的供应商对象，用于提供值
     * @param <V>      供应商对象提供的值的类型
     * @return 如果 supplier 已经是 SupplierTraceWrapper，则直接返回它；
     *         否则返回一个新的 SupplierTraceWrapper 实例，包含 supplier 和 traceId
     */

    /**
     * 从当前线程的MDC中获取追踪ID，并创建一个新的包装器实例
     *
     * @param supplier 需要被包装的Supplier对象
     * @param <V> Supplier返回值的类型
     * @return 包装后的SupplierTraceWrapper实例
     */
    public static <V> SupplierTraceWrapper<V> of(Supplier<V> supplier) {
        // 避免重复包装
        if (supplier instanceof SupplierTraceWrapper) {
            return (SupplierTraceWrapper<V>) supplier;
        }
        return new SupplierTraceWrapper<>(supplier, TraceUtils.getOrGenerateMDCTraceId());
    }

    /**
     * 执行被包装的Supplier对象并获取结果
     * <pre>
     * 1. 检查目标线程是否已有追踪ID，若有且与当前相同则直接执行
     * 2. 若目标线程没有追踪ID或与当前不同，则将当前追踪ID设置到目标线程的MDC中
     * 3. 执行完成后恢复MDC中的原有追踪ID（若存在）或清理追踪ID（若原来不存在）
     * </pre>
     * @return 原始Supplier执行后的返回值
     */
    @Override
    public V get() {
        String existTraceId = TraceUtils.getMDCTraceId().orElse(null);
        if (traceId == null || traceId.equals(existTraceId)) {
            return this.supplier.get();
        }

        TraceUtils.setMDCTraceId(traceId);
        try {
            return this.supplier.get();
        } finally {
            if (existTraceId != null) {
                TraceUtils.setMDCTraceId(existTraceId);
            } else {
                TraceUtils.removeMDCTraceId(traceId);
            }
        }
    }
}
