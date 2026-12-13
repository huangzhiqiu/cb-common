package com.github.mrbox.logtracing.autoconfigure;

import com.github.mrbox.logtracing.core.generator.TraceIdGenerator;
import com.github.mrbox.logtracing.core.generator.TraceIdGeneratorHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * TraceId 生成器自动配置，主要用于工具类，无业务影响，不受组件开关控制
 * <p>
 * 负责在 Spring 环境中配置 {@link TraceIdGenerator}，并将其注入到 {@link TraceIdGeneratorHolder}
 *
 * @author Zwk
 */
@Configuration(proxyBeanMethods = false)
public class TraceIdGeneratorAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(TraceIdGeneratorAutoConfiguration.class);

    /**
     * TraceId 生成器初始化器
     * <p>
     * 实现 {@link SmartInitializingSingleton} 接口，确保在所有单例 Bean 初始化完成后执行
     * <p>
     * 将 Spring 容器中的 {@link TraceIdGenerator} Bean 注入到 {@link TraceIdGeneratorHolder}
     *
     * @param generator Spring 容器中的 TraceIdGenerator Bean
     * @return 初始化器实例
     */
    @Bean
    @ConditionalOnBean(TraceIdGenerator.class)
    SmartInitializingSingleton traceIdGeneratorInitializer(TraceIdGenerator generator) {
        return () -> {
            TraceIdGeneratorHolder.setGenerator(generator);
            logger.info("TraceIdGenerator 已通过 Spring 自动配置注入: {}", generator.getClass().getName());
        };
    }
}
