package com.cb.consumer;

import com.cb.common.core.trace.TraceContextManager;
import com.cb.common.web.TraceIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 独立消费者集成测试：
 * 1) 证明从本地仓库引用 cb-common-starter 后，自动配置 Bean 已注册；
 * 2) 证明 HTTP 接口 200、traceId 响应头存在、返回体正确；
 * 3) 证明外部传入的 traceId 被原样透传并回写。
 *
 * <p>SB4 起 {@code @SpringBootTest} 不再自动配置 MockMvc，必须显式标注 {@link AutoConfigureMockMvc}，
 * 且该注解位于 spring-boot-webmvc-test 模块的新包名下。</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class DemoHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void starterAutoConfigurationBeansAreRegistered() {
        // 关键断言：不写任何 @Import / @ComponentScan，starter 靠 AutoConfiguration.imports 自动装配
        assertThat(applicationContext.getBeanNamesForType(TraceContextManager.class)).isNotEmpty();
        assertThat(applicationContext.getBeanNamesForType(TraceIdFilter.class)).isNotEmpty();
    }

    @Test
    void helloShouldReturn200AndTraceHeader() throws Exception {
        mockMvc.perform(get("/consumer/hello").param("name", "Benson"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Benson")));
    }

    @Test
    void echoShouldReturnDataAndTraceHeader() throws Exception {
        mockMvc.perform(post("/consumer/echo")
                        .contentType("application/json")
                        .content("{\"message\":\"hi\"}"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value("consumer-echo:hi"));
    }

    @Test
    void incomingTraceIdShouldBeEchoedBack() throws Exception {
        mockMvc.perform(get("/consumer/hello").header("X-Trace-Id", "consumer-fixed-001"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "consumer-fixed-001"));
    }
}
