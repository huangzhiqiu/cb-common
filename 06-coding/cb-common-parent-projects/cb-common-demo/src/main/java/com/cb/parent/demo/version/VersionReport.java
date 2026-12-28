package com.cb.parent.demo.version;

import java.util.Map;

/**
 * 版本对照报告。
 *
 * @param springBoot  实际运行的 Spring Boot 版本（来自 SpringBootVersion）
 * @param javaVersion 实际运行的 JDK 版本
 * @param declared    父 POM（cb-common-starter）中声明的版本（来自构建期资源过滤的 version.properties）
 * @param resolved    运行时 classpath 上实际解析到的版本
 */
public record VersionReport(
        String springBoot,
        String javaVersion,
        Map<String, String> declared,
        Map<String, String> resolved) {
}