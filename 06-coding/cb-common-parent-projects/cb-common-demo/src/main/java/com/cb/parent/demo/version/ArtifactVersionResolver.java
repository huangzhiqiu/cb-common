package com.cb.parent.demo.version;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Properties;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 解析 classpath 上某个 Maven 制品实际生效的版本号。
 *
 * <p>解析顺序（以「实际加载锚点类的那个 jar」为准）：</p>
 * <ol>
 *   <li>锚点类所在 jar 内的 {@code META-INF/maven/<groupId>/<artifactId>/pom.properties}；</li>
 *   <li>锚点类所在 jar 的文件名 {@code <artifactId>-<version>.jar}（兼容 Spring Boot 可执行 jar 内的嵌套 jar）；</li>
 *   <li>{@code ClassLoader#getResourceAsStream} 读取 pom.properties（仅当无法定位 jar 文件时兜底）；</li>
 *   <li>{@code Package#getImplementationVersion()}；</li>
 *   <li>都没有时返回 {@code unknown}。</li>
 * </ol>
 *
 * <p><strong>为什么不能直接用第 3 步？</strong> Surefire 3.5.6 会把 {@code surefire-shared-utils} 放到测试 JVM
 * classpath 最前面，它内部 shaded 了一份 commons-lang3 的 {@code pom.properties}（3.20.0）。
 * {@code getResourceAsStream} 会先命中这份 shaded 资源，导致版本误判；因此必须优先从锚点类自身的
 * CodeSource 读取。</p>
 */
public final class ArtifactVersionResolver {

    private static final String UNKNOWN = "unknown";

    private ArtifactVersionResolver() {
    }

    public static String resolve(String groupId, String artifactId, Class<?> anchor) {
        URL codeSource = codeSource(anchor);

        // 1) 锚点类所在 jar 内的 pom.properties
        String fromOwnJar = fromOwnJarPomProperties(codeSource, groupId, artifactId);
        if (fromOwnJar != null) {
            return fromOwnJar;
        }

        // 2) 锚点类所在 jar 文件名：<artifactId>-<version>.jar（兼容 jar:nested:...!/ 形式）
        String fromJarName = fromJarFileName(codeSource, artifactId);
        if (fromJarName != null) {
            return fromJarName;
        }

        // 3) classpath 资源兜底（仅当无法定位 jar 时）
        String fromClasspath = fromClasspathPomProperties(groupId, artifactId, anchor);
        if (fromClasspath != null) {
            return fromClasspath;
        }

        // 4) 清单 Implementation-Version
        Package anchorPackage = anchor.getPackage();
        if (anchorPackage != null) {
            String implementationVersion = anchorPackage.getImplementationVersion();
            if (implementationVersion != null && !implementationVersion.isBlank()) {
                return implementationVersion;
            }
        }
        return UNKNOWN;
    }

    private static URL codeSource(Class<?> anchor) {
        if (anchor.getProtectionDomain() == null || anchor.getProtectionDomain().getCodeSource() == null) {
            return null;
        }
        return anchor.getProtectionDomain().getCodeSource().getLocation();
    }

    private static String fromOwnJarPomProperties(URL codeSource, String groupId, String artifactId) {
        if (codeSource == null || !"file".equalsIgnoreCase(codeSource.getProtocol())) {
            return null;
        }
        File jarFile;
        try {
            jarFile = new File(codeSource.toURI());
        } catch (URISyntaxException | IllegalArgumentException ex) {
            return null;
        }
        if (!jarFile.isFile()) {
            return null;
        }
        String entryName = "META-INF/maven/" + groupId + "/" + artifactId + "/pom.properties";
        try (JarFile jar = new JarFile(jarFile)) {
            JarEntry entry = jar.getJarEntry(entryName);
            if (entry == null) {
                return null;
            }
            Properties properties = new Properties();
            try (InputStream in = jar.getInputStream(entry)) {
                properties.load(in);
            }
            String version = properties.getProperty("version");
            return (version == null || version.isBlank()) ? null : version.trim();
        } catch (IOException ex) {
            return null;
        }
    }

    private static String fromJarFileName(URL codeSource, String artifactId) {
        if (codeSource == null) {
            return null;
        }
        // 文件名形如 .../commons-lang3-3.22.0.jar 或 jar:nested:/app.jar/!BOOT-INF/lib/commons-lang3-3.22.0.jar!/
        Matcher matcher = Pattern.compile(Pattern.quote(artifactId) + "-([^/!]+)\\.jar")
                .matcher(codeSource.toString());
        if (matcher.find()) {
            String version = matcher.group(1);
            return version.isBlank() ? null : version;
        }
        return null;
    }

    private static String fromClasspathPomProperties(String groupId, String artifactId, Class<?> anchor) {
        String path = "META-INF/maven/" + groupId + "/" + artifactId + "/pom.properties";
        ClassLoader classLoader = anchor.getClassLoader();
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        if (classLoader == null) {
            return null;
        }
        try (InputStream in = classLoader.getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            Properties properties = new Properties();
            properties.load(in);
            String version = properties.getProperty("version");
            return (version == null || version.isBlank()) ? null : version.trim();
        } catch (IOException ex) {
            return null;
        }
    }
}