package com.github.mrbox.logtracing.core.toolkit;

import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 *
 * 支持链路追踪的线程池任务执行器
 * 继承自ThreadPoolTaskExecutor，自动为提交的任务添加链路追踪上下文传递功能
 *
 * @author Zwk
 */
public class TracedThreadPoolTaskExecutor extends ThreadPoolTaskExecutor {

    public TracedThreadPoolTaskExecutor() {
        super();
        // 设置默认装饰器，使用RunnableTraceWrapper包装，以支持链路追踪ID的传递
        super.setTaskDecorator(RunnableTraceWrapper::of);
    }

    /**
     * 设置自定义任务装饰器
     *
     * <p>此方法会将用户提供的装饰器与链路追踪装饰器组合使用。
     *
     * <p>执行顺序（从外到内）：
     * <ol>
     *   <li>链路追踪装饰器（RunnableTraceWrapper）- 设置 traceId 到 MDC</li>
     *   <li>用户自定义装饰器（taskDecorator） - 执行用户逻辑</li>
     *   <li>原始任务 - 执行业务代码</li>
     * </ol>
     *
     * @param taskDecorator 自定义装饰器
     */
    @Override
    public void setTaskDecorator(@NonNull TaskDecorator taskDecorator) {
        TaskDecorator wrappedTaskDecorator = runnable
                -> RunnableTraceWrapper.of(taskDecorator.decorate(runnable));
        super.setTaskDecorator(wrappedTaskDecorator);
    }
}
