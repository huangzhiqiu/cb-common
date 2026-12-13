package com.github.mrbox.logtracing.autoconfigure.config;

import com.github.mrbox.logtracing.autoconfigure.TracingProperties;
import com.github.mrbox.logtracing.core.enhancer.rabbit.RabbitEnhancerProcessor;
import com.github.mrbox.logtracing.core.enhancer.rabbit.impl.RabbitMDCTraceEnhancerProcessor;
import com.github.mrbox.logtracing.core.enhancer.rabbit.impl.RabbitSkyWalkingTraceEnhancerProcessor;
import com.github.mrbox.logtracing.core.enhancer.rabbit.impl.RabbitTraceEnhancer;
import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * Spring Rabbit链路追踪增强自动配置类
 * 用于自动配置Spring Rabbit的链路追踪增强功能
 *
 * @author Zwk
 */
@ConditionalOnClass({RabbitTemplate.class, AbstractRabbitListenerContainerFactory.class})
@EnableConfigurationProperties(TracingProperties.class)
@ConditionalOnProperty(prefix = TracingProperties.PREFIX, name = "rabbitmq.enabled", havingValue = "true", matchIfMissing = true)
public class SpringRabbitEnhancerAutoConfiguration implements SmartInitializingSingleton {

    @Autowired
    private TracingProperties properties;

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Autowired(required = false)
    private List<AbstractRabbitListenerContainerFactory<?>> containerFactories;


    /**
     * 在所有的单例对象创建完成后，执行对rabbitmq的功能增强
     */
    @Override
    public void afterSingletonsInstantiated() {

        if (rabbitTemplate == null && (containerFactories == null || containerFactories.isEmpty())) {
            return;
        }

        List<String> uppercasedDisableProcessors = properties.getRabbitmq().getDisableProcessors().stream()
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        // MDC 链路追踪增强器和 SkyWalking 链路追踪增强器
        List<RabbitEnhancerProcessor> processors = Arrays.asList(
                new RabbitMDCTraceEnhancerProcessor(),
                new RabbitSkyWalkingTraceEnhancerProcessor()
        );

        // 过滤掉被禁用的处理器
        List<RabbitEnhancerProcessor> finalProcessors = processors.stream()
                .filter(p -> !uppercasedDisableProcessors.contains(p.name().toUpperCase()))
                .collect(Collectors.toList());

        new RabbitTraceEnhancer(rabbitTemplate, containerFactories, finalProcessors).enhance();
    }
}
