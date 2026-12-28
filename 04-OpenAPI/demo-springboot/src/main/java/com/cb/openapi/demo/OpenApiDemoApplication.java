package com.cb.openapi.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OpenAPI 学习 Demo 启动类。
 *
 * <p>启动后访问：</p>
 * <ul>
 *     <li>Swagger UI：http://localhost:8081/swagger-ui.html</li>
 *     <li>OpenAPI JSON（v1 分组）：http://localhost:8081/v3/api-docs/v1</li>
 * </ul>
 */
@SpringBootApplication
public class OpenApiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenApiDemoApplication.class, args);
    }
}
