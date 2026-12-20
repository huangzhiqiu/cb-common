package com.example.upgradedemo.web;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消费方业务 Controller。
 *
 * <p>返回当前实际运行的 Spring Boot 版本、守卫内置的兼容矩阵与开关状态，
 * 便于浏览器 / curl 直观验证基座 parent 与守卫 starter 已生效。
 * 业务代码不直接引用守卫类，矩阵数据来自 starter jar 内的
 * {@code META-INF/upgrade/compatibility.properties}。</p>
 */
@RestController
@RequestMapping("/api/upgrade")
public class GuardInfoController {

    private static final String COMPATIBILITY_RESOURCE = "/META-INF/upgrade/compatibility.properties";

    private final Environment environment;

    public GuardInfoController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/info")
    public Map<String, Object> info() throws IOException {
        Properties props = loadCompatibility();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("springBootVersion", SpringBootVersion.getVersion());
        body.put("minimumVersion", props.getProperty("upgrade.compatibility.min-spring-boot", "4.1.0"));
        body.put("testedVersions", Arrays
                .stream(props.getProperty("upgrade.compatibility.tested-spring-boot", "").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList());
        body.put("guardEnabled", environment.getProperty("upgrade.guard.enabled", Boolean.class, true));
        body.put("message", "应用由 upgrade-version-guard-starter 守护启动；业务工程未做任何 @Import / @ComponentScan 引用守卫类");
        return body;
    }

    private Properties loadCompatibility() throws IOException {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream(COMPATIBILITY_RESOURCE)) {
            if (in != null) {
                props.load(in);
            }
        }
        return props;
    }
}
