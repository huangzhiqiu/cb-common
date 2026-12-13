package com.github.mrbox.logtracing.autoconfigure.config;

import com.github.mrbox.logtracing.autoconfigure.TracingProperties;
import com.github.mrbox.logtracing.core.interceptor.WebServiceInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

/**
 *
 * Web拦截器自动配置类
 * 用于自动配置Web请求的链路追踪拦截器
 *
 * @author Zwk
 */
@EnableConfigurationProperties(TracingProperties.class)
public class WebInterceptorAutoConfiguration {

    /**
     * Web服务拦截器配置
     *
     * @param properties 链路追踪配置属性
     * @return Web服务拦截器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @Order(Ordered.LOWEST_PRECEDENCE)
    WebServiceInterceptor webServiceInterceptor(TracingProperties properties) {
        TracingProperties.WebInterceptorConfig webConfig = properties.getWebInterceptor();

        // 将配置转换为拦截器配置对象
        WebServiceInterceptor.WebInterceptorConfig config = new WebServiceInterceptor.WebInterceptorConfig(
            webConfig.isAcceptHeaderTraceId(),
            webConfig.getMaxTraceIdLength(),
            webConfig.isValidateTraceIdFormat()
        );

        return new WebServiceInterceptor(config);
    }
}
