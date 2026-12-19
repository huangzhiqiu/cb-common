package com.acme.autoconfigure;

import com.acme.service.AcmeService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link AcmeAutoConfiguration} 的自动配置切片测试。
 *
 * <p>对齐官方《Testing your Auto-configuration》：默认装配、用户 Bean 覆盖回退、
 * 属性绑定、总开关关闭、{@link FilteredClassLoader} 模拟缺类回退。</p>
 */
class AcmeAutoConfigurationTests {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AcmeAutoConfiguration.class));

    /** 1) 默认装配：条件满足时注册默认 AcmeService。 */
    @Test
    void defaultServiceIsAutoConfigured() {
        runner.run(context -> assertThat(context).hasSingleBean(AcmeService.class));
    }

    /** 2) 用户自定义同类型 Bean 时，@ConditionalOnMissingBean 让自动配置回退。 */
    @Test
    void serviceBacksOffWhenUserDefinesOwnBean() {
        runner.withUserConfiguration(UserConfiguration.class).run(context -> {
            assertThat(context).hasSingleBean(AcmeService.class);
            assertThat(context).getBean("myService")
                    .isSameAs(context.getBean(AcmeService.class));
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class UserConfiguration {

        @Bean
        AcmeService myService(AcmeProperties properties) {
            return new AcmeService(properties);
        }
    }

    /** 3) 属性绑定：宽松绑定 acme.login-timeout=5s 到 Duration。 */
    @Test
    void propertyCanBeBound() {
        runner.withPropertyValues("acme.login-timeout=5s").run(context -> {
            AcmeProperties properties = context.getBean(AcmeProperties.class);
            assertThat(properties.getLoginTimeout().getSeconds()).isEqualTo(5);
            assertThat(context.getBean(AcmeService.class).getLoginTimeout().getSeconds()).isEqualTo(5);
        });
    }

    /** 4) 总开关关闭：整个自动配置不生效。 */
    @Test
    void backsOffWhenDisabled() {
        runner.withPropertyValues("acme.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(AcmeService.class));
    }

    /** 5) 缺类回退：模拟 AcmeService 不在 classpath，嵌套配置被 @ConditionalOnClass 跳过。 */
    @Test
    void serviceIsIgnoredIfLibraryIsNotPresent() {
        runner.withClassLoader(new FilteredClassLoader(AcmeService.class))
                .run(context -> assertThat(context).doesNotHaveBean("acmeService"));
    }
}
