package com.github.mrbox.logtracing.core.enhancer.rabbit.impl;

import com.github.mrbox.logtracing.core.consts.EnhancerProcessorEnum;
import com.github.mrbox.logtracing.core.consts.TraceConst;
import com.github.mrbox.logtracing.core.enhancer.rabbit.RabbitEnhancerProcessor;
import com.github.mrbox.logtracing.core.util.SkyWalkingUtils;
import com.github.mrbox.logtracing.core.util.SpringRabbitUtils;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.apache.skywalking.apm.toolkit.trace.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.util.ClassUtils;

import java.util.Map;

/**
 *
 * SkyWalking追踪增强器
 * 负责在消息接收过程中创建和管理SkyWalking的链路追踪信息
 *
 * @author Zwk
 */
public class RabbitSkyWalkingTraceEnhancerProcessor implements RabbitEnhancerProcessor {

    private static final Logger logger = LoggerFactory.getLogger(RabbitSkyWalkingTraceEnhancerProcessor.class);

    /**
     * 消息接收后的后处理器单例
     */
    private static final MessagePostProcessor AFTER_RECEIVE_PROCESSOR = new AfterReceivePostProcessor();

    /**
     * 方法调用通知单例
     */
    private static final MethodInterceptor METHOD_INTERCEPTOR = new InvocationMethodInterceptor();

    /**
     * 记录本次消费者线程是否设置了EntrySpan，如果设置了，在消费者结束后就清理，否则不清理
     */
    private static final ThreadLocal<Boolean> IS_EFFECTIVE = new ThreadLocal<>();
    /**
     * @return 增强器名称
     */
    @Override
    public String name() {
        return EnhancerProcessorEnum.SKY_WALKING.getName();
    }

    /**
     * 发送消息前对RabbitTemplate增强
     *
     * @param template RabbitTemplate实例
     */
    @Override
    public void enhance(RabbitTemplate template) {
        // 什么也不用做
    }

    /**
     * 收到消息时和消息消费完成后处理
     * @param factory 消费者工厂列表
     */
    @Override
    public void enhance(AbstractRabbitListenerContainerFactory<?> factory) {
        if (!isSupport()) {
            return;
        }
        SpringRabbitUtils.addAfterReceivePostProcessor(factory, AFTER_RECEIVE_PROCESSOR);
        SpringRabbitUtils.addAdviceChain(factory, METHOD_INTERCEPTOR);
    }


    /**
     * 消息接收后的后处理器实现
     * 负责在消息接收后创建SkyWalking的EntrySpan，建立分布式追踪链路
     */
    static class AfterReceivePostProcessor implements MessagePostProcessor {

        /**
         * 从消息头中提取SkyWalking的上下文信息，并创建EntrySpan
         *
         * @param message 接收到的消息
         * @return 处理后的消息
         * @throws AmqpException
         */
        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            IS_EFFECTIVE.remove();

            MessageProperties props = message.getMessageProperties();
            Map<String, Object> headers = props.getHeaders();
            logger.debug("AfterReceivePostProcessor 接收到消息，消息头为: {}", headers);

            if (headers == null) {
                return message;
            }

            String mdcTraceId = (String) headers.get(TraceConst.getMqHeaderTraceId());

            SkyWalkingUtils.getTraceId().ifPresent(traceId -> {
                logger.warn("SkyWalking链路可能存在生命周期问题，MQ消费者线程池请使用普通线程池。");
                Tracer.stopSpan();
            });

            try {
                // 创建SkyWalking EntrySpan，使消费者的性能信息以及调用的其他服务链路串联在当前消费者链路下
                ContextCarrierRef carrier = new ContextCarrierRef();
                CarrierItemRef items = carrier.items();

                while (items.hasNext()) {
                    items = items.next();
                    Object headerValue = headers.get(items.getHeadKey());
                    if (headerValue instanceof String) {
                        items.setHeadValue((String) headerValue);
                        if (logger.isDebugEnabled()) {
                            logger.debug("AfterReceivePostProcessor header - {}: {}", items.getHeadKey(), items.getHeadValue());
                        }
                    } else if (headerValue != null) {
                        logger.warn("AfterReceivePostProcessor header中 {} 不是字符串类型: {}", items.getHeadKey(), headerValue);
                    }
                }
                SpanRef spanRef = Tracer.createEntrySpan("RabbitMQ消费者", carrier);
                IS_EFFECTIVE.set(true);
                spanRef.tag("mq.topic", props.getReceivedExchange() + "/" + props.getReceivedRoutingKey());
                spanRef.tag("mq.queue", props.getConsumerQueue());
                spanRef.tag("mdc.trace_id", mdcTraceId);
                if (logger.isDebugEnabled()) {
                    logger.debug("AfterReceivePostProcessor 已创建 SkyWalking EntrySpan, traceId: {}", TraceContext.traceId());
                }


            } catch (Exception e) {
                logger.error("AfterReceivePostProcessor 创建 SkyWalking EntrySpan 时发生错误: {}", e.getMessage(), e);
            }


            return message;
        }
    }

    /**
     * 方法调用拦截器实现
     * 负责在消息处理方法执行完成后停止SkyWalking的Span
     */
    static class InvocationMethodInterceptor implements MethodInterceptor {

        /**
         * 执行原始方法，并在执行完成后停止SkyWalking的Span
         * 如果发生异常，会将异常信息记录到SkyWalking的链路中
         *
         * @param invocation 方法调用信息
         * @return 原始方法的返回值
         * @throws Throwable 原始方法执行过程中可能抛出的异常
         */
        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            Boolean effective = IS_EFFECTIVE.get();
            boolean isAvailable = effective != null && effective;
            try {
                return invocation.proceed();
            } catch (Throwable e) {
                // 将异常信息发送到SkyWalking链路中
                if (isAvailable && SkyWalkingUtils.isTracingActive()) {
                    ActiveSpan.error(e);
                }
                logger.error("MQ消费者处理消息时发生异常", e);
                throw e;
            } finally {
                IS_EFFECTIVE.remove();
                if (isAvailable) {
                    try {
                        Tracer.stopSpan();
                    } catch (Throwable e) {
                        logger.error("停止 SkyWalking span 异常: {}", e.getMessage(), e);
                    }
                }
            }
        }
    }

    private boolean isSupport() {
        ClassLoader classLoader = getClass().getClassLoader();
        return ClassUtils.isPresent("org.apache.skywalking.apm.agent.core.context.ContextManager", classLoader)
                && ClassUtils.isPresent("org.apache.skywalking.apm.toolkit.trace.TraceContext", classLoader);
    }
}
