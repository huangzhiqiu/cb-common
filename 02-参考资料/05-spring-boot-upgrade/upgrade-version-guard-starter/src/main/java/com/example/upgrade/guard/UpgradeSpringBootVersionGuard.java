package com.example.upgrade.guard;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringBootVersion;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * 运行时 Spring Boot 版本守卫（仅兜底，不负责升级、不修改版本）。
 *
 * <p>通过 {@code META-INF/spring.factories} 以 {@link ApplicationContextInitializer} SPI 登记，
 * 在应用上下文初始化阶段读取**实际运行**的 Spring Boot 版本：</p>
 * <ul>
 *   <li>低于兼容矩阵最低基线 → 抛 {@link UpgradeSpringBootVersionIncompatibleException}，
 *       由 {@link UpgradeSpringBootVersionFailureAnalyzer} 输出中文描述与行动建议；</li>
 *   <li>不低于最低基线但不在已验证矩阵内 → 只打 WARN，继续启动；</li>
 *   <li>版本无法识别（null / 空白）→ 只打 WARN，放行。</li>
 * </ul>
 *
 * <p>总开关：{@code upgrade.guard.enabled=false}（缺省 {@code true}），应急用。</p>
 */
public class UpgradeSpringBootVersionGuard implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    static final String ENABLED_PROPERTY = "upgrade.guard.enabled";
    static final String COMPATIBILITY_RESOURCE = "META-INF/upgrade/compatibility.properties";

    private static final Logger logger = LoggerFactory.getLogger(UpgradeSpringBootVersionGuard.class);

    private final Supplier<String> versionSupplier;

    public UpgradeSpringBootVersionGuard() {
        this(SpringBootVersion::getVersion);
    }

    /** 包可见构造器：允许单测注入版本供应函数，避免依赖真实 jar manifest。 */
    UpgradeSpringBootVersionGuard(Supplier<String> versionSupplier) {
        this.versionSupplier = versionSupplier;
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();
        if (!env.getProperty(ENABLED_PROPERTY, Boolean.class, true)) {
            return;
        }

        String actual = versionSupplier.get();
        if (actual == null || actual.isBlank()) {
            logger.warn("[upgrade] 未能识别当前 Spring Boot 版本，跳过版本守卫");
            return;
        }

        Compatibility compatibility = loadCompatibility();
        if (SemVer.compare(actual, compatibility.minVersion()) < 0) {
            throw new UpgradeSpringBootVersionIncompatibleException(actual, compatibility.minVersion());
        }

        boolean tested = compatibility.testedVersions().stream()
                .anyMatch(v -> SemVer.sameMinor(actual, v));
        if (!tested) {
            logger.warn("[upgrade] 当前 Spring Boot 版本 {} 不在已验证矩阵 {} 内，继续启动；如遇异常请反馈",
                    actual, compatibility.testedVersions());
        }
    }

    /**
     * 读取兼容矩阵；读取失败只告警并回退内置默认值，守卫自身不成为新的故障点。
     */
    private static Compatibility loadCompatibility() {
        Properties props = new Properties();
        try (InputStream in = UpgradeSpringBootVersionGuard.class.getClassLoader()
                .getResourceAsStream(COMPATIBILITY_RESOURCE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ex) {
            logger.warn("[upgrade] 读取兼容矩阵失败，使用内置默认值", ex);
        }
        String min = props.getProperty("upgrade.compatibility.min-spring-boot", "4.1.0");
        List<String> tested = Arrays
                .stream(props.getProperty("upgrade.compatibility.tested-spring-boot", "4.1.3,4.2.0").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return new Compatibility(min, tested);
    }

    record Compatibility(String minVersion, List<String> testedVersions) {
    }
}
