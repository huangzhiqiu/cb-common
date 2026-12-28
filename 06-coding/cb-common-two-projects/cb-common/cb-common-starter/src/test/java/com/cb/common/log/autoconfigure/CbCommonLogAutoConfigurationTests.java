package com.cb.common.log.autoconfigure;

import com.cb.common.log.aspect.ControllerLogAspect;
import com.cb.common.log.aspect.ServiceLogAspect;
import com.cb.common.log.config.CbCommonLogProperties;
import com.cb.common.log.core.TraceConfig;
import com.cb.common.log.core.TraceContextManager;
import com.cb.common.log.web.HttpAccessLogFilter;
import com.cb.common.log.web.TraceIdFilter;
import com.cb.common.log.websocket.WsTraceHandshakeInterceptor;
import jakarta.servlet.Filter;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link CbCommonLogAutoConfiguration} 的自动配置切片测试。
 *
 * <p>对齐官方《Testing your Auto-configuration》推荐的 {@link ApplicationContextRunner} 写法，覆盖：
 * 默认装配、用户自定义 Bean 覆盖回退、总开关关闭、属性绑定并传导到 TraceConfig、
 * 以及用 {@link FilteredClassLoader} 模拟 Servlet / AspectJ / WebSocket 缺类时的条件回退。</p>
 */
class CbCommonLogAutoConfigurationTests {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CbCommonLogAutoConfiguration.class));

    @Test
    void shouldRegisterAllBeansByDefault() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(CbCommonLogProperties.class);
            assertThat(context).hasSingleBean(TraceConfig.class);
            assertThat(context).hasSingleBean(TraceContextManager.class);
            // Servlet 能力（测试 classpath 含 jakarta.servlet）
            assertThat(context).hasSingleBean(TraceIdFilter.class);
            assertThat(context).hasSingleBean(HttpAccessLogFilter.class);
            // AOP 能力（测试 classpath 含 aspectjweaver）
            assertThat(context).hasSingleBean(ControllerLogAspect.class);
            assertThat(context).hasSingleBean(ServiceLogAspect.class);
            // WebSocket 能力（测试 classpath 含 spring-websocket）
            assertThat(context).hasSingleBean(WsTraceHandshakeInterceptor.class);
        });
    }

    @Test
    void shouldBackOffWhenUserDefinesOwnTraceContextManager() {
        runner.withUserConfiguration(UserTraceConfiguration.class).run(context -> {
            assertThat(context).hasSingleBean(TraceContextManager.class);
            assertThat(context).getBean("myTraceContextManager")
                    .isSameAs(context.getBean(TraceContextManager.class));
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class UserTraceConfiguration {

        @Bean
        TraceContextManager myTraceContextManager(TraceConfig traceConfig) {
            return new TraceContextManager(traceConfig);
        }
    }

    @Test
    void shouldBackOffEverythingWhenTotalSwitchDisabled() {
        runner.withPropertyValues("cb.common.log.enabled=false").run(context -> {
            assertThat(context).doesNotHaveBean(CbCommonLogProperties.class);
            assertThat(context).doesNotHaveBean(TraceContextManager.class);
            assertThat(context).doesNotHaveBean(TraceIdFilter.class);
            assertThat(context).doesNotHaveBean(ControllerLogAspect.class);
            assertThat(context).doesNotHaveBean(WsTraceHandshakeInterceptor.class);
        });
    }

    @Test
    void shouldBindPropertiesAndPropagateToTraceConfig() {
        runner.withPropertyValues(
                        "cb.common.log.trace.header-name=X-Test-Id",
                        "cb.common.log.trace.mdc-key=testTraceId",
                        "cb.common.log.trace.max-length=128")
                .run(context -> {
                    CbCommonLogProperties properties = context.getBean(CbCommonLogProperties.class);
                    assertThat(properties.getTrace().getHeaderName()).isEqualTo("X-Test-Id");
                    assertThat(properties.getTrace().getMdcKey()).isEqualTo("testTraceId");
                    assertThat(properties.getTrace().getMaxLength()).isEqualTo(128);

                    // Properties -> TraceConfig 的 @Bean 转换应拿到绑定后的值
                    TraceConfig traceConfig = context.getBean(TraceConfig.class);
                    assertThat(traceConfig.headerName()).isEqualTo("X-Test-Id");
                    assertThat(traceConfig.mdcKey()).isEqualTo("testTraceId");
                    assertThat(traceConfig.maxLength()).isEqualTo(128);
                });
    }

    @Test
    void shouldBackOffServletBeansWhenServletApiMissing() {
        runner.withClassLoader(new FilteredClassLoader(Filter.class)).run(context -> {
            assertThat(context).doesNotHaveBean(TraceIdFilter.class);
            assertThat(context).doesNotHaveBean(HttpAccessLogFilter.class);
            // 纯 Java 内核不依赖 Servlet，缺 servlet-api 时仍应正常装配
            assertThat(context).hasSingleBean(TraceContextManager.class);
        });
    }

    @Test
    void shouldBackOffAspectsWhenAspectjMissing() {
        runner.withClassLoader(new FilteredClassLoader(Aspect.class)).run(context -> {
            assertThat(context).doesNotHaveBean(ControllerLogAspect.class);
            assertThat(context).doesNotHaveBean(ServiceLogAspect.class);
            // 非 AOP 能力不受影响
            assertThat(context).hasSingleBean(TraceContextManager.class);
        });
    }

    @Test
    void shouldBackOffWebSocketWhenWebSocketClassesMissing() {
        runner.withClassLoader(new FilteredClassLoader(WebSocketHandler.class)).run(context ->
                assertThat(context).doesNotHaveBean(WsTraceHandshakeInterceptor.class));
    }
}
