package com.github.mrbox.logtracing.autoconfigure.config;

import com.github.mrbox.logtracing.autoconfigure.TracingProperties;
import com.github.mrbox.logtracing.autoconfigure.processor.AsyncConfigurerProxyProcessor;
import com.github.mrbox.logtracing.autoconfigure.processor.TraceExecutorBeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 *
 * @author Zwk
 */
public class SpringThreadPoolExecutorAutoConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = TracingProperties.PREFIX, name = "enable-pool-task-executor-enhance", havingValue = "true")
    public TraceExecutorBeanPostProcessor traceExecutorBeanPostProcessor() {
        return new TraceExecutorBeanPostProcessor();
    }

    @Bean
    @ConditionalOnProperty(prefix = TracingProperties.PREFIX, name = "enable-async-configurer-executor-enhance", havingValue = "true")
    public AsyncConfigurerProxyProcessor asyncConfigurerBeanPostProcessor() {
        return new AsyncConfigurerProxyProcessor();
    }

}
