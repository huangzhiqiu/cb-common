package com.example.upgrade.guard;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/**
 * 把 {@link UpgradeSpringBootVersionIncompatibleException} 翻译为可读的中文 {@link FailureAnalysis}：
 * 描述里给出当前版本与最低要求，行动建议里给出升级路径与应急关闭方式。
 *
 * <p>通过 {@code META-INF/spring.factories} 以 {@code FailureAnalyzer} SPI 登记。</p>
 */
public class UpgradeSpringBootVersionFailureAnalyzer
        extends AbstractFailureAnalyzer<UpgradeSpringBootVersionIncompatibleException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, UpgradeSpringBootVersionIncompatibleException cause) {
        String description = "版本基座与当前 Spring Boot 版本不兼容：当前 "
                + cause.getActualVersion() + "，最低要求 " + cause.getMinimumVersion() + "。";
        String action = "请将 spring-boot.version（或基座 parent 版本）升级到 " + cause.getMinimumVersion()
                + " 及以上；若暂时无法升级，请改用与当前 Spring Boot 版本对应的基座制品线；"
                + "应急情况下可临时设置 upgrade.guard.enabled=false 关闭守卫（不推荐长期使用）。";
        return new FailureAnalysis(description, action, cause);
    }
}
