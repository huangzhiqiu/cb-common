package com.cb.parent.demo.version;

import com.alibaba.fastjson2.JSON;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Preconditions;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.springframework.boot.SpringBootVersion;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * 汇总「父 POM 声明的版本」与「运行时实际解析的版本」，用于验证版本基座是否生效。
 *
 * <p>本类同时作为 7 个 common 包的冒烟入口（引用各自的锚点类），确保依赖确实在 classpath 上。</p>
 */
@Service
public class VersionReportService {

    private static final String DECLARED_RESOURCE = "version.properties";
    private static final String UNKNOWN = "unknown";

    /** key 与 version.properties / 接口返回的 JSON 字段保持一致 */
    private static final List<ManagedArtifact> ARTIFACTS = List.of(
            new ManagedArtifact("guava", "com.google.guava", "guava", Preconditions.class),
            new ManagedArtifact("commons-lang3", "org.apache.commons", "commons-lang3", StringUtils.class),
            new ManagedArtifact("hutool-all", "cn.hutool", "hutool-all", StrUtil.class),
            new ManagedArtifact("fastjson2", "com.alibaba.fastjson2", "fastjson2", JSON.class),
            new ManagedArtifact("commons-collections4", "org.apache.commons", "commons-collections4", CollectionUtils.class),
            new ManagedArtifact("commons-io", "commons-io", "commons-io", IOUtils.class),
            new ManagedArtifact("jsoup", "org.jsoup", "jsoup", Jsoup.class)
    );

    private final Properties declaredProperties;

    public VersionReportService() {
        this(loadDeclaredProperties());
    }

    VersionReportService(Properties declaredProperties) {
        this.declaredProperties = declaredProperties;
    }

    public VersionReport current() {
        Map<String, String> declared = new LinkedHashMap<>();
        declared.put("spring-boot", declaredProperties.getProperty("spring-boot", UNKNOWN));
        for (ManagedArtifact artifact : ARTIFACTS) {
            declared.put(artifact.key(), declaredProperties.getProperty(artifact.key(), UNKNOWN));
        }

        Map<String, String> resolved = new LinkedHashMap<>();
        String springBootVersion = SpringBootVersion.getVersion();
        resolved.put("spring-boot", springBootVersion == null ? UNKNOWN : springBootVersion);
        for (ManagedArtifact artifact : ARTIFACTS) {
            resolved.put(artifact.key(), ArtifactVersionResolver.resolve(artifact.groupId(), artifact.artifactId(), artifact.anchor()));
        }

        return new VersionReport(resolved.get("spring-boot"), System.getProperty("java.version"), declared, resolved);
    }

    private static Properties loadDeclaredProperties() {
        Properties properties = new Properties();
        ClassLoader classLoader = VersionReportService.class.getClassLoader();
        try (InputStream in = classLoader.getResourceAsStream(DECLARED_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("classpath 中缺少 " + DECLARED_RESOURCE + "，请确认已开启 Maven 资源过滤");
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new IllegalStateException("读取 " + DECLARED_RESOURCE + " 失败", ex);
        }
        return properties;
    }

    private record ManagedArtifact(String key, String groupId, String artifactId, Class<?> anchor) {
    }
}