package com.example.acmedemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * acme-spring-boot-starter 的独立消费应用启动类。
 *
 * <p>本工程与 starter 源码工程 {@code acme-spring-boot-starter-parent} 是两个完全独立的 Maven 项目：
 * 不继承其父 POM、不依赖其源码目录，只通过坐标
 * {@code com.example:acme-spring-boot-starter:1.0.0-SNAPSHOT} 从本地仓库（或 Nexus）引用制品。</p>
 *
 * <p>注意包名：本类在 {@code com.example.acmedemo}，而 starter 的自动配置类在 {@code com.acme.autoconfigure}，
 * 二者不在同一组件扫描根下。本类没有任何 {@code @Import} / {@code @ComponentScan} 去扫描 starter，
 * starter 完全依靠
 * {@code META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports}
 * 被 Spring Boot 自动装配——这正是 starter 与普通 jar 的关键区别。</p>
 *
 * <p>启动后访问：<a href="http://localhost:8081/api/acme/info">http://localhost:8081/api/acme/info</a></p>
 */
@SpringBootApplication
public class AcmeDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcmeDemoApplication.class, args);
    }
}
