package com.acme.autoconfigure;

import com.acme.service.AcmeService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * acme 自动配置类（官方最小骨架的完整形态）。
 *
 * <p>要点：</p>
 * <ul>
 *   <li>标注 {@link AutoConfiguration}，并通过 imports 文件登记，只能被自动装配机制加载；</li>
 *   <li>类级 {@link ConditionalOnProperty} 提供总开关 {@code acme.enabled}，默认开启；</li>
 *   <li>可选能力放到静态嵌套 {@code @Configuration(proxyBeanMethods = false)}，
 *       并用 {@link ConditionalOnClass} 隔离，缺类时整个嵌套配置不被加载，避免 NoClassDefFoundError；</li>
 *   <li>{@link ConditionalOnMissingBean} 允许使用方声明同类型 Bean 覆盖默认实现。</li>
 * </ul>
 */
@AutoConfiguration
@EnableConfigurationProperties(AcmeProperties.class)
@ConditionalOnProperty(prefix = "acme", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class AcmeAutoConfiguration {

    /** 可选能力：仅当 classpath 存在 AcmeService 时装配。 */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "com.acme.service.AcmeService")
    static class AcmeServiceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        AcmeService acmeService(AcmeProperties properties) {
            return new AcmeService(properties);
        }
    }
}
