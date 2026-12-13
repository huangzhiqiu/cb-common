package com.cb.sample;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 端到端切片：启动完整 Spring 上下文（含 starter 自动装配、AOP、Filter、WebSocket 配置），
 * 验证 HTTP 接口 200、traceId 响应头存在、返回体正确。
 *
 * <p>SB4 起 {@code @SpringBootTest} 不再自动配置 MockMvc，必须显式标注 {@link AutoConfigureMockMvc}。</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class DemoHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void helloShouldReturn200AndTraceHeader() throws Exception {
        mockMvc.perform(get("/demo/hello").param("name", "Benson"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Benson")));
    }

    @Test
    void echoShouldReturnDataAndTraceHeader() throws Exception {
        mockMvc.perform(post("/demo/echo")
                        .contentType("application/json")
                        .content("{\"message\":\"hi\"}"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value("echo:hi"));
    }

    @Test
    void incomingTraceIdShouldBeEchoedBack() throws Exception {
        mockMvc.perform(get("/demo/hello").header("X-Trace-Id", "fixed-trace-001"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "fixed-trace-001"));
    }
}
