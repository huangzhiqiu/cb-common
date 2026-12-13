package com.github.mrbox.logtracing.core.enhancer.rabbit.impl;

import com.github.mrbox.logtracing.core.consts.EnhancerProcessorEnum;
import com.github.mrbox.logtracing.core.consts.TraceConst;
import com.github.mrbox.logtracing.core.enhancer.rabbit.RabbitEnhancerProcessor;
import com.github.mrbox.logtracing.core.util.SpringRabbitUtils;
import com.github.mrbox.logtracing.core.util.TraceUtils;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Map;

/**
 *
 * @author Zwk
 */
public class RabbitMDCTraceEnhancerProcessor implements RabbitEnhancerProcessor {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMDCTraceEnhancerProcessor.class);

    /**
     * 消息发布前的后处理器单例
     */
    private static final MessagePostProcessor BEFORE_PUBLISH_PROCESSOR = new BeforePublishPostProcessor();

    /**
     * 消息接收后的后处理器单例
     */
    private static final MessagePostProcessor AFTER_RECEIVE_PROCESSOR = new AfterReceivePostProcessor();

    /**
     * 方法调用通知单例
     */
    private static final MethodInterceptor METHOD_INTERCEPTOR = new InvocationMethodInterceptor();


    /**
     * @return 增强器名称
     */
    @Override
    public String name() {
        return EnhancerProcessorEnum.MDC.getName();
    }

    /**
     * 发送消息前对RabbitTemplate增强
     *
     * @param template RabbitTemplate实例
     */
    @Override
    public void enhance(RabbitTemplate template) {
        SpringRabbitUtils.addBeforePublishPostProcessors(template, BEFORE_PUBLISH_PROCESSOR);
    }

    /**
     * 收到消息时和消息消费完成后处理
     * @param factory 消费者工厂列表
     */
    @Override
    public void enhance(AbstractRabbitListenerContainerFactory<?> factory) {
        SpringRabbitUtils.addAfterReceivePostProcessor(factory, AFTER_RECEIVE_PROCESSOR);
        SpringRabbitUtils.addAdviceChain(factory, METHOD_INTERCEPTOR);
    }

    /**
     * 消息发布前的后处理器实现
     * 负责在消息发送前将当前线程的追踪ID添加到消息头中
     */
    static class BeforePublishPostProcessor implements MessagePostProcessor {

        /**从当前线程的MDC中获取追踪ID，并添加到消息头中
         *
         * @param message 待处理的消息
         * @return 处理后的消息
         * @throws AmqpException
         */
        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            // 添加mdc里的traceId到消息头
            message.getMessageProperties().setHeader(TraceConst.getMqHeaderTraceId(), TraceUtils.getOrGenerateMDCTraceId());
            return message;
        }
    }


    /**
     * 消息接收后的后处理器实现
     * 负责在消息接收后从消息头中提取追踪ID并设置到当前线程的MDC中
     */
    static class AfterReceivePostProcessor implements MessagePostProcessor {
        /**从消息头中提取追踪ID，并设置到当前线程的MDC中
         *
         * @param message 接收到的消息
         * @return 处理后的消息
         * @throws AmqpException
         */
        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            MessageProperties props = message.getMessageProperties();
            Map<String, Object> headers = props.getHeaders();
            logger.debug("AfterReceivePostProcessor 接收到消息，消息头为: {}", headers);

            if (headers == null) {
                return message;
            }

            // 从消息头中获取traceId，保存到mdc
            if (headers.containsKey(TraceConst.getMqHeaderTraceId())) {
                TraceUtils.setMDCTraceId((String) headers.get(TraceConst.getMqHeaderTraceId()));
            } else {
                logger.debug("消息头中未找到 traceId，生产者可能没有使用本组件");
                String traceId = TraceUtils.getOrGenerateMDCTraceId();
                TraceUtils.setMDCTraceIdIfNotExist(traceId);
            }

            return message;
        }
    }

    /**
     * 方法调用拦截器实现
     * 负责在消息处理方法执行完成后清理MDC中的追踪ID
     */
    static class InvocationMethodInterceptor implements MethodInterceptor {

        /**
         * 拦截方法调用
         *
         * 执行原始方法，并在执行完成后清理MDC中的追踪ID
         *
         * @param invocation 方法调用信息
         * @return 原始方法的返回值
         * @throws Throwable 原始方法执行过程中可能抛出的异常
         */
        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            try {
                return invocation.proceed();
            } catch (Throwable e) {
                logger.error("MQ消费者处理消息时发生异常", e);
                throw e;
            } finally {
                // 清理mdc中的 traceId
                TraceUtils.removeMDCTraceId();
            }
        }
    }
}
