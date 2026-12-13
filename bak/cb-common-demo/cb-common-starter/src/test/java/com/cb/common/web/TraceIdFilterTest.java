package com.cb.common.web;

import com.cb.common.core.trace.TraceConfig;
import com.cb.common.core.trace.TraceContextManager;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * TraceIdFilter：响应头回写、MDC 建立与清理、dispatch 类型过滤。
 */
class TraceIdFilterTest {

    private final TraceContextManager manager =
            new TraceContextManager(TraceConfig.builder().build());
    private final TraceIdFilter filter = new TraceIdFilter(manager, true, "X-Trace-Id");

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void shouldSetResponseHeaderAndCleanMdcAfterChain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/demo/hello");
        request.addHeader("X-Trace-Id", "upstream-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader("X-Trace-Id")).isEqualTo("upstream-123");
        verify(chain).doFilter(request, response);
        // doFilter 返回后作用域已关闭，MDC 被清理
        assertThat(MDC.get("traceId")).isNull();
    }

    @Test
    void shouldGenerateTraceIdWhenHeaderMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/demo/hello");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader("X-Trace-Id")).isNotBlank().hasSize(32);
    }

    @Test
    void shouldSkipForwardDispatch() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/demo/hello");
        request.setDispatcherType(DispatcherType.FORWARD);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader("X-Trace-Id")).isNull();
        verify(chain).doFilter(request, response);
    }
}
