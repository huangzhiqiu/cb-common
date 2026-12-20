package com.example.upgradedemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * upgrade-version-guard-demo 端到端集成测试。
 *
 * <p>与 starter 内部的 {@code UpgradeSpringBootVersionGuardTests}（单元测试，注入版本供应函数）
 * 不同，这里启动完整 Spring Boot 应用 + 真实 Servlet 容器（RANDOM_PORT）+ MockMvc，
 * 站在“外部消费工程”的角度验证：</p>
 * <ol>
 *   <li>仅靠 Maven 坐标引入 starter，守卫通过 {@code spring.factories} SPI 自动登记，
 *       当前 SB 4.1.3 在兼容矩阵内，上下文正常启动；</li>
 *   <li>Web 端点返回实际运行版本、最低基线与已验证矩阵；</li>
 * </ol>
 *
 * <p>SB 4.1 起 {@code @AutoConfigureMockMvc} 位于 {@code org.springframework.boot.webmvc.test.autoconfigure}
 * 包，由 {@code spring-boot-webmvc-test} 模块提供。</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class UpgradeVersionDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    /** 1) 上下文正常加载：守卫读取真实运行版本 4.1.3，在已验证矩阵内，不阻断启动。 */
    @Test
    void contextLoads() {
    }

    /** 2) 信息端点返回当前 SB 版本、最低基线与已验证矩阵。 */
    @Test
    void infoEndpointReturnsRuntimeVersionAndMatrix() throws Exception {
        mockMvc.perform(get("/api/upgrade/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.springBootVersion").value("4.1.3"))
                .andExpect(jsonPath("$.minimumVersion").value("4.1.0"))
                .andExpect(jsonPath("$.testedVersions[0]").value("4.1.3"))
                .andExpect(jsonPath("$.guardEnabled").value(true))
                .andExpect(jsonPath("$.message").exists());
    }
}
