package com.acme.autoconfigure;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * acme starter 的配置属性，命名空间为自有前缀 {@code acme}（不占用 spring / server / management）。
 *
 * <p>字段级 Javadoc 会被 spring-boot-configuration-processor 抽取为配置元数据 description。</p>
 */
@ConfigurationProperties("acme")
public class AcmeProperties {

    /** Whether to check the location of acme resources. */
    private boolean checkLocation = true;

    /** Timeout for establishing a connection to the acme server. */
    private Duration loginTimeout = Duration.ofSeconds(3);

    public boolean isCheckLocation() {
        return this.checkLocation;
    }

    public void setCheckLocation(boolean checkLocation) {
        this.checkLocation = checkLocation;
    }

    public Duration getLoginTimeout() {
        return this.loginTimeout;
    }

    public void setLoginTimeout(Duration loginTimeout) {
        this.loginTimeout = loginTimeout;
    }
}
