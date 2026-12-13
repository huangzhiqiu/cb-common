package com.github.mrbox.logtracing.core.toolkit;

import com.github.mrbox.logtracing.core.util.TraceUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceCrossThread;

/**
 *
 * Runnable接口的链路追踪包装器
 * 用于在异步环境中传递和保持追踪上下文
 *
 * @author Zwk
 */
@TraceCrossThread
public class RunnableTraceWrapper implements Runnable {
    /**
     * 原始Runnable对象
     */
    final Runnable runnable;

    /**
     * 创建包装器时的traceId
     */
    final String traceId;

    /**
     * @param runnable 需要被包装的Runnable对象
     * @param traceId 当前线程的追踪ID
     */
    public RunnableTraceWrapper(Runnable runnable, String traceId) {
        this.runnable = runnable;
        this.traceId = traceId;
    }

    /**
     * 创建一个Runnable的链路追踪包装器
     *
     * @param runnable 需要被包装的Runnable对象
     * @return 包装后的RunnableTraceWrapper实例
     */
    public static RunnableTraceWrapper of(Runnable runnable) {
        // 避免重复包装
        if (runnable instanceof RunnableTraceWrapper) {
            return (RunnableTraceWrapper) runnable;
        }

        return new RunnableTraceWrapper(runnable, TraceUtils.getOrGenerateMDCTraceId());
    }

    /**
     * 执行被包装的Runnable对象
     * <pre>
     * 1. 检查目标线程是否已有追踪ID，若有且与当前相同则直接执行
     * 2. 若目标线程没有追踪ID或与当前不同，则将当前追踪ID设置到目标线程的MDC中
     * 3. 执行完成后恢复MDC中的原有追踪ID（若存在）或清理追踪ID（若原来不存在）
     * </pre>
     */
    @Override
    public void run() {
        String existTraceId = TraceUtils.getMDCTraceId().orElse(null);
        if (traceId == null || traceId.equals(existTraceId)) {
            this.runnable.run();
            return;
        }

        TraceUtils.setMDCTraceId(traceId);
        try {
            this.runnable.run();
        } finally {
            if (existTraceId != null) {
                TraceUtils.setMDCTraceId(existTraceId);
            } else {
                TraceUtils.removeMDCTraceId(traceId);
            }
        }
    }
}
