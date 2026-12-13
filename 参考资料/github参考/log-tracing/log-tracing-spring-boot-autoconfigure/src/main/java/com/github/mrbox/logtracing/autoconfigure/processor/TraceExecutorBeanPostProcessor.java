package com.github.mrbox.logtracing.autoconfigure.processor;

import com.github.mrbox.logtracing.core.toolkit.ContextCopyingDecorator;
import com.github.mrbox.logtracing.core.toolkit.TracedThreadPoolTaskExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

/**
 * ThreadPoolTaskExecutor线程池自动增强处理器
 * 拦截 Spring 容器中所有的 ThreadPoolTaskExecutor，为其注入链路追踪装饰器
 * @author Zwk
 */
public class TraceExecutorBeanPostProcessor implements BeanPostProcessor {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    // 链路追踪装饰器
    protected final TaskDecorator tracingDecorator = new ContextCopyingDecorator();

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        // 拦截 ThreadPoolTaskExecutor 及其子类（TracedThreadPoolTaskExecutor除外）
        if (bean instanceof ThreadPoolTaskExecutor && !(bean instanceof TracedThreadPoolTaskExecutor)) {
            enhanceExecutor((ThreadPoolTaskExecutor) bean, beanName);
        }
        return bean;
    }

    protected void enhanceExecutor(ThreadPoolTaskExecutor executor, String beanName) {
        // 1. 获取该线程池原本配置的 TaskDecorator
        TaskDecorator existingDecorator = getExistingDecorator(executor);

        // 2. 如果原本没有装饰器，直接设置
        if (existingDecorator == null) {
            executor.setTaskDecorator(tracingDecorator);
            logger.info("已为线程池 [{}] 开启链路追踪增强 (无原有装饰器)", beanName);
        }
        // 3. 如果原本有装饰器，且不是ContextCopyingDecorator，则进行组合
        else if (!(existingDecorator instanceof ContextCopyingDecorator)) {
            // 创建一个组合装饰器：先执行原有的，再套上ContextCopyingDecorator
            TaskDecorator compositeDecorator = runnable -> {
                // 先应用用户的装饰
                Runnable userDecorated = existingDecorator.decorate(runnable);
                // 再应用追踪装饰器
                return tracingDecorator.decorate(userDecorated);
            };

            executor.setTaskDecorator(compositeDecorator);
            logger.info("已为线程池 [{}] 开启链路追踪增强 (组合原有装饰器: {})", beanName, existingDecorator.getClass().getSimpleName());
        }
    }

    /**
     * 通过反射获取现有的 TaskDecorator
     */
    private TaskDecorator getExistingDecorator(ThreadPoolTaskExecutor executor) {
        try {
            Field field = ReflectionUtils.findField(ThreadPoolTaskExecutor.class, "taskDecorator");
            if (field != null) {
                ReflectionUtils.makeAccessible(field);
                return (TaskDecorator) field.get(executor);
            }
        } catch (Exception e) {
            logger.warn("通过反射获取线程池的 taskDecorator 出现异常:{}", e.getMessage(), e);
        }
        return null;
    }
}
