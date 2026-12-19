package com.acme.service;

import com.acme.autoconfigure.AcmeProperties;
import java.time.Duration;

/**
 * 模拟“被 starter 集成的技术能力 / 外部库客户端”。
 *
 * <p>真实项目中该类通常来自第三方 jar（例如 {@code org.example:acme-library}）；
 * 这里放在自动配置模块内部，使骨架无需任何无法解析的外部坐标即可编译、测试。</p>
 */
public class AcmeService {

    private final AcmeProperties properties;

    public AcmeService(AcmeProperties properties) {
        this.properties = properties;
    }

    public boolean isCheckLocation() {
        return properties.isCheckLocation();
    }

    public Duration getLoginTimeout() {
        return properties.getLoginTimeout();
    }

    /** 示例业务方法，便于在消费方 demo 中验证 Bean 已装配。 */
    public String describe() {
        return "AcmeService[checkLocation=" + isCheckLocation()
                + ", loginTimeout=" + getLoginTimeout().getSeconds() + "s]";
    }
}
