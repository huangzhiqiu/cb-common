package com.github.mrbox.logtracing.autoconfigure;

import com.github.mrbox.logtracing.core.consts.EnhancerProcessorEnum;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collection;
import java.util.Collections;

/**
 * 日志组件的配置属性类。
 *
 * @author Zwk
 */
@Data
@ConfigurationProperties(prefix = TracingProperties.PREFIX)
public class TracingProperties {

    public static final String PREFIX = "mr-box.tracing";

    /**
     * 组件总开关，默认开启
     */
    private boolean enabled = true;

    /**
     * 是否启用自动增强所有ThreadPoolTaskExecutor实例，默认关闭
     */
    private boolean enablePoolTaskExecutorEnhance = false;
    /**
     * 是否启用自动增强AsyncConfigurer线程池执行器实例，默认关闭
     */
    private boolean enableAsyncConfigurerExecutorEnhance = false;

    /**
     * Web拦截器配置
     */
    private WebInterceptorConfig webInterceptor = new WebInterceptorConfig();

    /**
     * RabbitMQ配置
     */
    private RabbitMQ rabbitmq = new RabbitMQ();

    /**
     * 追踪ID的键名配置
     */
    private KeyNames keyNames = new KeyNames();

    @Data
    public static class WebInterceptorConfig {
        /**
         * <pre>
         * 是否接受请求头中的traceId
         *
         * true: 从请求头中读取traceId（默认，适用于内部服务）
         * false: 忽略请求头中的traceId，总是生成新的（适用于最上游服务/API Gateway）
         *
         * 建议：
         *   面向客户端的最上游服务（API Gateway）：设置为 false
         *   内部微服务：设置为 true（默认）
         * </pre>
         */
        private boolean acceptHeaderTraceId = true;

        /**
         * <pre>
         * traceId 最大长度限制（字符数）
         *
         * 超过此长度的 traceId 将被截断，并记录警告日志
         * 默认值：256
         * 设置为 0 或负数表示不限制长度
         *
         * </pre>
         */
        private int maxTraceIdLength = 256;

        /**
         * <pre>
         * 是否启用 traceId 格式验证
         * true: 只接受符合格式规范的 traceId
         * false: 不验证格式（默认）
         * 如果服务是面向客户端的，且设置了acceptHeaderTraceId = true，推荐启用，防止日志注入攻击
         *
         * 允许的字符：字母、数字、中划线(-)、下划线(_)、点(.)
         * </pre>
         */
        private boolean validateTraceIdFormat = false;
    }

    @Data
    public static class RabbitMQ {
        /**
         * 是否启用RabbitMQ的链路追踪增强
         */
        private boolean enabled = true;

        /**
         * 禁用的增强器名称列表，不区分大小写。默认空。
         * @see EnhancerProcessorEnum
         */
        private Collection<String> disableProcessors = Collections.emptyList();
    }

    /**
     * 追踪ID的键名配置
     * 允许用户自定义键名，避免与其他组件冲突
     */
    @Data
    public static class KeyNames {
        /**
         * MDC中的trace id键名
         * 默认值：traceId
         */
        private String mdcTraceId = "traceId";

        /**
         * HTTP请求头、响应头中的trace id键名
         * 默认值：X-TraceId
         */
        private String httpHeaderTraceId = "X-TraceId";

        /**
         * MQ消息header中的trace id键名
         * 默认值：mdc-trace-id
         */
        private String mqHeaderTraceId = "mdc-trace-id";
    }

}
