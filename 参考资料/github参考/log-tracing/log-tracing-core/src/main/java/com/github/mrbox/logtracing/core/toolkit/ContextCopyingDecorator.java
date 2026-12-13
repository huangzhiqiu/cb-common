package com.github.mrbox.logtracing.core.toolkit;

import org.springframework.core.task.TaskDecorator;

/**
 * 链路追踪上下文装饰器
 * 负责将当前的 MDC 上下文传递给异步任务
 * @author Zwk
 */
public class ContextCopyingDecorator implements TaskDecorator {
    @Override
    public Runnable decorate(Runnable runnable) {
        return RunnableTraceWrapper.of(runnable);
    }
}
