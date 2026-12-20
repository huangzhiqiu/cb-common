package com.example.upgrade.guard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/**
 * {@link UpgradeSpringBootVersionGuard} 与 {@link UpgradeSpringBootVersionFailureAnalyzer} 的单元测试。
 *
 * <p>通过包可见构造器注入版本供应函数，不依赖真实 jar manifest 版本；用 {@link MockEnvironment}
 * 模拟配置项。覆盖：已验证版本放行、未验证但兼容只告警、低于基线抛异常、总开关关闭放行、
 * 版本未知放行、FailureAnalyzer 中文文案。</p>
 */
class UpgradeSpringBootVersionGuardTests {

    private GenericApplicationContext context() {
        GenericApplicationContext context = new GenericApplicationContext();
        context.setEnvironment(new MockEnvironment());
        return context;
    }

    private GenericApplicationContext contextWith(String property, String value) {
        GenericApplicationContext context = new GenericApplicationContext();
        MockEnvironment env = new MockEnvironment();
        env.setProperty(property, value);
        context.setEnvironment(env);
        return context;
    }

    /** 1) 已验证矩阵内的 4.1.3：不抛异常，正常通过。 */
    @Test
    void passesWithTestedVersion413() {
        new UpgradeSpringBootVersionGuard(() -> "4.1.3").initialize(context());
    }

    /** 2) 已验证矩阵内的 4.2.0：不抛异常，正常通过。 */
    @Test
    void passesWithTestedVersion420() {
        new UpgradeSpringBootVersionGuard(() -> "4.2.0").initialize(context());
    }

    /** 3) 不低于最低基线但不在已验证矩阵（4.3.0）：不抛异常，仅 WARN 日志。 */
    @Test
    void warnsForUntestedButCompatibleVersion() {
        new UpgradeSpringBootVersionGuard(() -> "4.3.0").initialize(context());
    }

    /** 4) 低于最低基线（3.5.16）：抛专用异常，携带 actual / minimum 版本。 */
    @Test
    void throwsWhenBelowMinimum() {
        UpgradeSpringBootVersionGuard guard = new UpgradeSpringBootVersionGuard(() -> "3.5.16");
        UpgradeSpringBootVersionIncompatibleException ex = catchThrowableOfType(
                () -> guard.initialize(context()), UpgradeSpringBootVersionIncompatibleException.class);
        assertThat(ex.getActualVersion()).isEqualTo("3.5.16");
        assertThat(ex.getMinimumVersion()).isEqualTo("4.1.0");
    }

    /** 5) 低于基线但总开关关闭：守卫放行（应急开关生效）。 */
    @Test
    void passesWhenGuardDisabled() {
        new UpgradeSpringBootVersionGuard(() -> "3.5.16")
                .initialize(contextWith(UpgradeSpringBootVersionGuard.ENABLED_PROPERTY, "false"));
    }

    /** 6) 版本供应返回 null / 空白：不抛异常，仅 WARN 放行。 */
    @Test
    void passesWhenVersionUnknown() {
        new UpgradeSpringBootVersionGuard(() -> null).initialize(context());
        new UpgradeSpringBootVersionGuard(() -> "  ").initialize(context());
    }

    /** 7) FailureAnalyzer：description 含实际/最低版本，action 含升级路径与应急关闭建议。 */
    @Test
    void failureAnalyzerProducesChineseAnalysis() {
        UpgradeSpringBootVersionFailureAnalyzer analyzer = new UpgradeSpringBootVersionFailureAnalyzer();
        UpgradeSpringBootVersionIncompatibleException cause =
                new UpgradeSpringBootVersionIncompatibleException("3.5.16", "4.1.0");
        FailureAnalysis analysis = analyzer.analyze(cause, cause);
        assertThat(analysis.getDescription()).contains("3.5.16", "4.1.0");
        assertThat(analysis.getAction()).contains("升级", UpgradeSpringBootVersionGuard.ENABLED_PROPERTY + "=false");
    }
}
