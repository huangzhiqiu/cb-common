package com.github.mrbox.logtracing.autoconfigure.config;

import com.github.mrbox.logtracing.core.interceptor.FeignInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

/**
 *
 * Feign拦截器自动配置类
 * 用于自动配置Feign客户端的链路追踪拦截器
 *
 * 注意：使用 @ConditionalOnClass(name = "...") 而不是直接引用类，
 * 避免在 Feign 不存在时导致 ClassNotFoundException
 *
 * @author Zwk
 */
@ConditionalOnClass(name = "feign.RequestInterceptor")
public class FeignInterceptorAutoConfiguration {

    /**
     * Feign请求拦截器配置
     *
     * @return Feign请求拦截器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @Order(Ordered.LOWEST_PRECEDENCE)
    FeignInterceptor feignRequestInterceptor() {
        return new FeignInterceptor();
    }
}
