package com.example.upgradedemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * upgrade-version-guard-starter 的独立消费应用启动类。
 *
 * <p>本工程与 starter 源码工程是两个完全独立的 Maven 项目：parent 继承
 * {@code upgrade-spring-boot-parent}，仅通过坐标
 * {@code com.example.upgrade:upgrade-version-guard-starter:1.0.0-SNAPSHOT}
 * 从本地仓库（或 Nexus）引用制品。</p>
 *
 * <p>注意包名：本类在 {@code com.example.upgradedemo}，守卫类在
 * {@code com.example.upgrade.guard}，二者不在同一组件扫描根下；本类没有任何
 * {@code @Import} / {@code @ComponentScan} 去引用守卫类。守卫通过
 * {@code META-INF/spring.factories} 的 {@code ApplicationContextInitializer} SPI
 * 在上下文初始化阶段自动生效。</p>
 *
 * <p>启动后访问：<a href="http://localhost:8082/api/upgrade/info">http://localhost:8082/api/upgrade/info</a></p>
 */
@SpringBootApplication
public class UpgradeVersionDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(UpgradeVersionDemoApplication.class, args);
    }
}
