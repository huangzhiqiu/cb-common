package com.cb.parent.demo.version;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 版本对齐测试：父 POM 声明的每个版本，必须与运行时 classpath 上实际解析到的版本一致。
 */
class VersionAlignmentTest {

    private static final Set<String> EXPECTED_KEYS = Set.of(
            "spring-boot", "guava", "commons-lang3", "hutool-all",
            "fastjson2", "commons-collections4", "commons-io", "jsoup");

    @Test
    void declaredVersionsShouldMatchResolvedVersions() {
        VersionReport report = new VersionReportService().current();

        assertEquals(EXPECTED_KEYS, report.declared().keySet(), "version.properties 的键集合应与受管制品一致");
        assertEquals(EXPECTED_KEYS, report.resolved().keySet(), "解析结果的键集合应与受管制品一致");

        report.declared().forEach((key, declaredVersion) -> {
            assertFalse(declaredVersion.contains("@"), "资源过滤未生效：" + key + "=" + declaredVersion);
            assertEquals(declaredVersion, report.resolved().get(key),
                    key + " 声明版本与运行时解析版本不一致（声明=" + declaredVersion + "，解析=" + report.resolved().get(key) + "）");
        });

        assertTrue(report.javaVersion().startsWith("21"), "应运行在 JDK 21 上，实际=" + report.javaVersion());
        // 不锁死小版本：父 POM 默认 4.1.x，但允许在子工程 / CI 用 -Dspring-boot.version=4.2.x 覆盖升级
        assertTrue(report.springBoot().startsWith("4."), "基线应为 Spring Boot 4.x，实际=" + report.springBoot());
    }
}