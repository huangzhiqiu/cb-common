package com.github.mrbox.logtracing.core.enhancer.rabbit;

import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 *
 * @author Zwk
 */
public interface RabbitEnhancerProcessor {
    /**
     * @return 增强器名称
     */
    String name();

    /**
     * 对RabbitTemplate增强
     *
     * @param template RabbitTemplate实例
     */
    void enhance(RabbitTemplate template);

    /**
     * 对消费者工厂增强
     *
     * @param factory 消费者工厂列表
     */
    void enhance(AbstractRabbitListenerContainerFactory<?> factory);
}
