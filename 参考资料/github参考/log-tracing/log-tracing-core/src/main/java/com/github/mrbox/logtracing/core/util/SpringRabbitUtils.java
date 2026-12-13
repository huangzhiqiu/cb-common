package com.github.mrbox.logtracing.core.util;

import org.aopalliance.aop.Advice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *
 * 提供一下操作 Spring Rabbit的相关方法
 *
 * @author Zwk
 */
public class SpringRabbitUtils {

    private static final Logger logger = LoggerFactory.getLogger(SpringRabbitUtils.class);

    public static void addBeforePublishPostProcessors(RabbitTemplate rabbitTemplate, MessagePostProcessor processor) {
        rabbitTemplate.removeBeforePublishPostProcessor(processor);
        rabbitTemplate.addBeforePublishPostProcessors(processor);
        logger.debug("已向 RabbitMQ rabbitTemplate添加 beforePublishPostProcessor: {}", processor);
    }
    /**
     * 向RabbitMQ消费者工厂中添加消息后处理器
     * 如果列表中已经存在该处理器，则忽略
     *
     * @param targetContainerFactory
     * @param processor
     */
    public static void addAfterReceivePostProcessor(AbstractRabbitListenerContainerFactory<?> targetContainerFactory, MessagePostProcessor processor) {
        // 通过反射获取现有的processor列表，通常是空的
        List<MessagePostProcessor> newProcessorList = new ArrayList<>();
        boolean existingGeted = false;
        try {
            Field field = AbstractRabbitListenerContainerFactory.class.getDeclaredField("afterReceivePostProcessors");
            field.setAccessible(true);
            MessagePostProcessor[] existingProcessors = (MessagePostProcessor[]) field.get(targetContainerFactory);
            if (existingProcessors != null && existingProcessors.length > 0) {
                newProcessorList.addAll(Arrays.asList(existingProcessors));
            }
            existingGeted = true;
        } catch (Exception e) {
            logger.warn("获取 RabbitMQ 消费者工厂现有的 afterReceivePostProcessors 失败", e);
        }

        // 如果获取现有处理器失败，放弃增强，避免影响业务功能
        if (existingGeted && processor != null && !newProcessorList.contains(processor)) {
            newProcessorList.add(processor);
            targetContainerFactory.setAfterReceivePostProcessors(newProcessorList.toArray(new MessagePostProcessor[0]));
            logger.debug("已向 RabbitMQ 消费者工厂添加 afterReceivePostProcessor: {}", processor);
        } else if (!existingGeted) {
            logger.warn("无法获取现有处理器，放弃添加追踪处理器以避免覆盖潜在的现有处理器。RabbitMQ 追踪可能失效。");
        } else {
            logger.debug("已忽略 afterReceivePostProcessor: {}", processor);
        }
    }

    /**
     * 向RabbitMQ消费者工厂中添加消息处理拦截器，可在消息消费前和消费后进行拦截处理
     */
    public static void addAdviceChain(AbstractRabbitListenerContainerFactory<?> targetContainerFactory, Advice advice) {
        // 获取当前的 Advice 列表，通常是空的
        Advice[] existingAdvices = targetContainerFactory.getAdviceChain();
        List<Advice> newAdviceList = new ArrayList<>();

        if (existingAdvices != null && existingAdvices.length > 0) {
            newAdviceList.addAll(Arrays.asList(existingAdvices));
        }
        if (advice != null && !newAdviceList.contains(advice)) {
            newAdviceList.add(advice);
            Advice[] adviceChain = newAdviceList.toArray(new Advice[0]);
            targetContainerFactory.setAdviceChain(adviceChain);
            logger.debug("已向 RabbitMQ 消费者工厂添加 invocationAdvice: {}", advice);
        } else {
            logger.debug("已忽略 invocationAdvice: {}", advice);
        }
    }
}
