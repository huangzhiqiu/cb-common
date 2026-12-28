package com.cb.openapi.demo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * springdoc 文档元信息配置。
 *
 * <p>这里只定义 Bearer 认证方案，用于 Swagger UI 的 Authorize 交互；Demo 未引入
 * Spring Security，不会真正拦截请求。真实项目请替换为 JWT 校验与安全过滤链。</p>
 *
 * <p>注意：本 Demo <b>不使用全局 security</b>，而是在需要保护的 Controller 上标注
 * {@code @SecurityRequirement(name = "bearerAuth")}。原因是 springdoc/Swagger Core
 * 对 {@code @Operation(security = {})} 空数组会按“未设置”处理并省略该字段，无法可靠
 * 表达“登录接口豁免全局鉴权”；按 Controller/方法显式标注更直观，也不会误伤公开接口。
 * 若确实要用全局 security + 豁免，需在生成后的 OpenAPI 上用定制器补空数组。</p>
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI cbOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OpenAPI 学习 Demo API")
                        .description("JDK 21 + Spring Boot 4.1 + springdoc-openapi 3.1 示例："
                                + "统一响应、校验、分页、错误模型与 Bearer 文档鉴权。")
                        .version("v1")
                        .contact(new Contact().name("cb-common 学习包")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("本地环境")))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("先调用 /api/v1/auth/token 获取 token，再填入此处")));
    }
}
