package com.example.acmedemo;

import com.acme.service.AcmeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * acme-demo 端到端集成测试。
 *
 * <p>与 starter 内部的 {@code AcmeAutoConfigurationTests}（切片测试，只测自动配置类本身）不同，
 * 这里启动完整 Spring Boot 应用 + 真实 Servlet 容器（RANDOM_PORT）+ MockMvc，
 * 站在“外部消费工程”的角度验证：</p>
 * <ol>
 *   <li>仅靠 Maven 坐标引入 starter，{@link AcmeService} 就被自动装配进业务上下文；</li>
 *   <li>demo 的 {@code application.yml}（acme.check-location=false / login-timeout=8s）
 *       成功绑定并传导到自动装配的 Bean；</li>
 *   <li>业务 Controller 能注入该 Bean 并通过 HTTP 返回正确 JSON。</li>
 * </ol>
 *
 * <p>SB 4.1 起 {@code @AutoConfigureMockMvc} 位于 {@code org.springframework.boot.webmvc.test.autoconfigure}
 * 包，由 {@code spring-boot-webmvc-test} 模块提供。</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AcmeDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private AcmeService acmeService;

    @Test
    void acmeServiceIsAutoConfiguredAndDemoPropertiesWin() {
        // 1) 容器中恰好有一个 AcmeService（来自 starter 的默认自动配置，业务工程未声明）
        assertThat(applicationContext.getBeanNamesForType(AcmeService.class)).hasSize(1);

        // 2) demo application.yml 的值覆盖 starter 默认值，证明属性绑定链路贯通
        assertThat(acmeService.isCheckLocation()).isFalse();
        assertThat(acmeService.getLoginTimeout().getSeconds()).isEqualTo(8);
    }

    @Test
    void infoEndpointShouldReturnAutoConfiguredServiceState() throws Exception {
        mockMvc.perform(get("/api/acme/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.starter").value("com.example:acme-spring-boot-starter:1.0.0-SNAPSHOT"))
                .andExpect(jsonPath("$.checkLocation").value(false))
                .andExpect(jsonPath("$.loginTimeoutSeconds").value(8))
                .andExpect(jsonPath("$.serviceDescribe").value(containsString("checkLocation=false")))
                .andExpect(jsonPath("$.serviceDescribe").value(containsString("loginTimeout=8s")))
                .andExpect(jsonPath("$.message").exists());
    }
}
