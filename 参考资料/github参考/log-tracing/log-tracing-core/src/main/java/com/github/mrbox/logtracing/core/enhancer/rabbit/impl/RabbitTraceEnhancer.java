package com.github.mrbox.logtracing.core.enhancer.rabbit.impl;

import com.github.mrbox.logtracing.core.enhancer.TraceEnhancer;
import com.github.mrbox.logtracing.core.enhancer.rabbit.RabbitEnhancerProcessor;
import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Collection;
import java.util.List;

/**
 *
 * 用于增强Spring Rabbit的生产者和消费者
 *
 * @author Zwk
 */
public class RabbitTraceEnhancer implements TraceEnhancer {

    /**
     * Rabbit模板，用于发送消息前对消息进行处理，如设置header头信息等
     */
    private final RabbitTemplate rabbitTemplate;

    /**
     * Rabbit监听容器工厂列表，用于配置消息消费者
     */
    private final Collection<AbstractRabbitListenerContainerFactory<?>> containerFactories;

    /**
     * 增强处理器列表，提供具体的处理器实现
     */
    private final List<RabbitEnhancerProcessor> enhancerProcessors;

    /**
     *
     * @param rabbitTemplate Rabbit模板
     * @param containerFactories Rabbit监听容器工厂列表
     * @param enhancerProcessors 增强处理器列表
     */
    public RabbitTraceEnhancer(RabbitTemplate rabbitTemplate, Collection<AbstractRabbitListenerContainerFactory<?>> containerFactories, List<RabbitEnhancerProcessor> enhancerProcessors) {
        this.rabbitTemplate = rabbitTemplate;
        this.containerFactories = containerFactories;
        this.enhancerProcessors = enhancerProcessors;
    }


    /**
     * 对Spring Rabbit增强
     */
    @Override
    public void enhance() {
        for (RabbitEnhancerProcessor processor : enhancerProcessors) {
            // 为rabbitTemplate执行增强
            if (rabbitTemplate != null) {
                processor.enhance(rabbitTemplate);
            }

            // 为containerFactory执行增强
            if (containerFactories != null && !containerFactories.isEmpty()) {
                for (AbstractRabbitListenerContainerFactory<?> containerFactory : containerFactories) {
                    processor.enhance(containerFactory);
                }
            }
        }
    }
}
