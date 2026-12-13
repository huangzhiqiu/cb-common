package com.cb.common.log.autoconfigure;

import com.cb.common.log.aspect.ControllerLogAspect;
import com.cb.common.log.aspect.ServiceLogAspect;
import com.cb.common.log.config.CbCommonLogProperties;
import com.cb.common.log.core.TraceConfig;
import com.cb.common.log.core.TraceContextManager;
import com.cb.common.log.web.HttpAccessLogFilter;
import com.cb.common.log.web.TraceIdFilter;
import com.cb.common.log.websocket.WsTraceHandshakeInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * cb-common 日志 / 链路自动装配。
 *
 * <p>总开关 {@code cb.common.log.enabled}（默认 true）。servlet / AOP / WebSocket 能力拆到独立
 * 嵌套配置类，并用 {@link ConditionalOnClass} 保护：宿主缺少对应依赖时该能力静默不装配，
 * 不会因 NoClassDefFoundError 导致启动失败。</p>
 */
@AutoConfiguration
@EnableConfigurationProperties(CbCommonLogProperties.class)
@ConditionalOnProperty(prefix = "cb.common.log", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CbCommonLogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TraceConfig cbTraceConfig(CbCommonLogProperties properties) {
        CbCommonLogProperties.Trace trace = properties.getTrace();
        return TraceConfig.builder()
                .headerName(trace.getHeaderName())
                .mdcKey(trace.getMdcKey())
                .spanIdKey(trace.getSpanIdKey())
                .responseHeader(trace.isResponseHeader())
                .useProjectTraceId(trace.isUseProjectTraceId())
                .maxLength(trace.getMaxLength())
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceContextManager traceContextManager(TraceConfig traceConfig) {
        return new TraceContextManager(traceConfig);
    }

    /** Servlet 过滤器能力（traceId 建立 + HTTP 访问日志）。 */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "jakarta.servlet.Filter")
    static class ServletFilterConfiguration {

        @Bean
        @ConditionalOnProperty(prefix = "cb.common.log.trace", name = "enabled",
                havingValue = "true", matchIfMissing = true)
        public TraceIdFilter traceIdFilter(TraceContextManager manager, TraceConfig config) {
            return new TraceIdFilter(manager, config.responseHeader(), config.headerName());
        }

        @Bean
        @ConditionalOnProperty(prefix = "cb.common.log.http", name = "enabled",
                havingValue = "true", matchIfMissing = true)
        public HttpAccessLogFilter httpAccessLogFilter(CbCommonLogProperties properties) {
            return new HttpAccessLogFilter(properties.getHttp().getSlowThresholdMs());
        }
    }

    /** AOP 切面能力（Controller / Service 日志）。 */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
    static class AopLogConfiguration {

        @Bean
        @ConditionalOnProperty(prefix = "cb.common.log.controller", name = "enabled",
                havingValue = "true", matchIfMissing = true)
        public ControllerLogAspect controllerLogAspect() {
            return new ControllerLogAspect();
        }

        @Bean
        @ConditionalOnProperty(prefix = "cb.common.log.service", name = "enabled",
                havingValue = "true", matchIfMissing = true)
        public ServiceLogAspect serviceLogAspect() {
            return new ServiceLogAspect();
        }
    }

    /** WebSocket 握手 trace 能力（消息级装饰器由业务 WebSocketConfig 手动包装）。 */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.web.socket.WebSocketHandler")
    @ConditionalOnProperty(prefix = "cb.common.log.websocket", name = "enabled",
            havingValue = "true", matchIfMissing = true)
    static class WebSocketLogConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WsTraceHandshakeInterceptor wsTraceHandshakeInterceptor(
                TraceContextManager manager, TraceConfig config) {
            return new WsTraceHandshakeInterceptor(manager, config.headerName());
        }
    }
}
