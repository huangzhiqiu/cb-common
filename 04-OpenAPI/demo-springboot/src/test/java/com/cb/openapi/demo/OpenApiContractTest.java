package com.cb.openapi.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * OpenAPI 契约生成测试：
 * <ol>
 *     <li>验证 /v3/api-docs/v1 可访问且包含关键路径、安全方案；</li>
 *     <li>验证 Swagger UI 静态页面可访问；</li>
 *     <li>把生成的契约导出到 target/openapi/openapi.json，供 CI Lint / diff / 代码生成使用。</li>
 * </ol>
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiDocsShouldContainPathsAndSecurityScheme() throws Exception {
        mockMvc.perform(get("/v3/api-docs/v1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("OpenAPI 学习 Demo API"))
                .andExpect(jsonPath("$.paths['/api/v1/books']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/books/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/token']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists())
                // 图书接口标注了 @SecurityRequirement
                .andExpect(jsonPath("$.paths['/api/v1/books'].get.security[0].bearerAuth").exists())
                // 登录接口为公开接口，不生成 security 字段
                .andExpect(jsonPath("$.paths['/api/v1/auth/token'].post.security").doesNotExist());
    }

    @Test
    void swaggerUiPageShouldBeAvailable() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void exportOpenApiJsonToTarget() throws Exception {
        String json = mockMvc.perform(get("/v3/api-docs/v1"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        Path output = Path.of("target", "openapi", "openapi.json");
        Files.createDirectories(output.getParent());
        Files.writeString(output, json, StandardCharsets.UTF_8);

        org.junit.jupiter.api.Assertions.assertTrue(Files.size(output) > 0,
                "导出的 OpenAPI 文件不应为空：" + output);
    }
}
