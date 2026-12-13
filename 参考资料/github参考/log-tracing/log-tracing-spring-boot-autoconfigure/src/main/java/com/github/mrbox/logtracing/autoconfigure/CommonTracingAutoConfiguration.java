package com.github.mrbox.logtracing.autoconfigure;

import com.github.mrbox.logtracing.autoconfigure.config.FeignInterceptorAutoConfiguration;
import com.github.mrbox.logtracing.autoconfigure.config.SpringRabbitEnhancerAutoConfiguration;
import com.github.mrbox.logtracing.autoconfigure.config.SpringThreadPoolExecutorAutoConfiguration;
import com.github.mrbox.logtracing.autoconfigure.config.WebInterceptorAutoConfiguration;
import com.github.mrbox.logtracing.core.consts.TraceConst;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.util.StringUtils;

/**
 *
 * 通用链路追踪自动配置类
 *
 * @author Zwk
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication
@ConditionalOnProperty(prefix = TracingProperties.PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(TracingProperties.class)
@AutoConfigureAfter(TraceIdGeneratorAutoConfiguration.class)
@Import({
        SpringRabbitEnhancerAutoConfiguration.class,
        WebInterceptorAutoConfiguration.class,
        FeignInterceptorAutoConfiguration.class,
        SpringThreadPoolExecutorAutoConfiguration.class
})
public class CommonTracingAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(CommonTracingAutoConfiguration.class);

    /**
     * 初始化键名配置
     * @param properties 属性配置
     */
    CommonTracingAutoConfiguration(TracingProperties properties) {
        TracingProperties.KeyNames keyNames = properties.getKeyNames();
        if (!StringUtils.hasText(keyNames.getMdcTraceId())) {
            throw new IllegalArgumentException("属性配置错误：keyNames.mdcTraceId 键名配置项不能为空");
        }
        if (!StringUtils.hasText(keyNames.getHttpHeaderTraceId())) {
            throw new IllegalArgumentException("属性配置错误：keyNames.httpHeaderTraceId 键名配置项不能为空");
        }
        if (!StringUtils.hasText(keyNames.getMqHeaderTraceId())) {
            throw new IllegalArgumentException("属性配置错误：keyNames.mqHeaderTraceId 键名配置项不能为空");
        }

        TraceConst.initialize(keyNames.getMdcTraceId(), keyNames.getHttpHeaderTraceId(), keyNames.getMqHeaderTraceId());

        logger.info("追踪ID键名配置已初始化: MDC={}, HTTP={}, MQ={}",
            keyNames.getMdcTraceId(),
            keyNames.getHttpHeaderTraceId(),
            keyNames.getMqHeaderTraceId());
    }

}
