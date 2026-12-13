package com.github.mrbox.logtracing.core.toolkit;


import org.springframework.lang.NonNull;

import java.util.concurrent.*;

/**
 *
 * @author Zwk
 */
public class TracedThreadPoolExecutor extends ThreadPoolExecutor {

    public TracedThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue);
    }

    public TracedThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory);
    }
    public TracedThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, RejectedExecutionHandler handler) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, handler);
    }

    public TracedThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
    }

    /**
     * <pre>
     * 任务会被包装为 RunnableTraceWrapper，以支持链路追踪ID的传递
     *
     * 如后续需调用 {@link #remove(Runnable)}方法，该<code>execute</code>方法必须传入{@link RunnableTraceWrapper#of(Runnable)}包装的对象作为入参，并在remove()时传入同一个对象。
     *
     * ⚠️ 注意：RunnableTraceWrapper.of(runnable) 每次调用都会返回新实例，不能用于替代原始包装对象调用 remove() 方法。
     *
     * 示例代码：
     *
     *  TracedThreadPoolExecutor executor = ...;
     *
     *  // 原始任务
     *  Runnable originalTask = () -> {
     *      // 任务逻辑...
     *  };
     *
     *  // 包装任务
     *  RunnableTraceWrapper wrappedTask = RunnableTraceWrapper.of(originalTask);
     *
     *  // 提交任务
     *  executor.execute(wrappedTask);
     *
     *  // 删除任务，必须传 <code>wrappedTask</code>，不能传<code>originalTask</code>，也不能传<code>RunnableTraceWrapper.of(originalTask)</code>
     *  executor.remove(wrappedTask);
     *
     * </pre>
     */
    @Override
    public void execute(@NonNull Runnable command) {
        super.execute(RunnableTraceWrapper.of(command));
    }

}
