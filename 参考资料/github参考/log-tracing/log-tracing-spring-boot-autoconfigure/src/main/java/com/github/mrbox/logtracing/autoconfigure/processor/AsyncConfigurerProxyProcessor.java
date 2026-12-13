package com.github.mrbox.logtracing.autoconfigure.processor;

import com.github.mrbox.logtracing.core.toolkit.RunnableTraceWrapper;
import com.github.mrbox.logtracing.core.toolkit.TracedThreadPoolTaskExecutor;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.scheduling.annotation.AsyncConfigurer;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.Executor;

/**
 * @author Zwk
 */
public class AsyncConfigurerProxyProcessor implements BeanPostProcessor {
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof AsyncConfigurer) {
            // 对 AsyncConfigurer Bean 生成动态代理对象
            return Proxy.newProxyInstance(
                    bean.getClass().getClassLoader(),
                    bean.getClass().getInterfaces(),
                    new AsyncConfigurerInvocationHandler(bean)
            );
        }
        return bean;
    }

    /**
     * 拦截 getAsyncExecutor 方法
     */
    private static class AsyncConfigurerInvocationHandler implements InvocationHandler {
        // 被代理的原始 AsyncConfigurer Bean
        private final Object targetBean;

        public AsyncConfigurerInvocationHandler(Object targetBean) {
            this.targetBean = targetBean;
        }

        /**
         * 拦截所有方法调用：仅处理 getAsyncExecutor 方法
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("getAsyncExecutor".equals(method.getName()) && method.getParameterCount() == 0) {
                Executor executor = (Executor) method.invoke(targetBean, args);
                if (executor == null) {
                    return null;
                }
                if (executor instanceof TracedThreadPoolTaskExecutor) {
                    return executor;
                }

                return (Executor) command -> {
                    executor.execute(RunnableTraceWrapper.of(command));
                };
            }

            // 非目标方法，直接调用原方法
            return method.invoke(targetBean, args);
        }
    }
}
