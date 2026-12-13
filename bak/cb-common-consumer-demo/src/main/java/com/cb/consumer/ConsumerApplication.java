package com.cb.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 独立消费者启动类。
 *
 * <p>本工程不继承 cb-common-demo-parent，也不依赖 cb-common-demo 的源码，
 * 只通过 Maven 坐标 {@code com.cb:cb-common-starter:1.0.0-SNAPSHOT} 从本地仓库（或 Nexus）引用，
 * 用于证明“公共包安装到仓库后，外部项目可直接引用并自动装配”。</p>
 *
 * <p>启动后访问：</p>
 * <ul>
 *   <li>GET  http://localhost:8081/consumer/hello?name=Benson</li>
 *   <li>POST http://localhost:8081/consumer/echo</li>
 *   <li>WS   ws://localhost:8081/ws/consumer</li>
 * </ul>
 */
@SpringBootApplication
public class ConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConsumerApplication.class, args);
    }
}
