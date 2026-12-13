package com.cb.common.core.trace;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TraceContextManager 解析链与 MDC 作用域回滚的单元测试。
 */
class TraceContextManagerTest {

    private final TraceContextManager manager =
            new TraceContextManager(TraceConfig.builder().build());

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void shouldUseIncomingTraceIdWhenValid() {
        try (TraceScope scope = manager.start("abc123-XYZ._-")) {
            assertThat(MDC.get("traceId")).isEqualTo("abc123-XYZ._-");
            assertThat(MDC.get("spanId")).hasSize(16);
            assertThat(scope.get("traceId")).isEqualTo("abc123-XYZ._-");
        }
        // 进入前 MDC 为空，close 后应被精准移除（而非残留）
        assertThat(MDC.get("traceId")).isNull();
        assertThat(MDC.get("spanId")).isNull();
    }

    @Test
    void shouldGenerateWhenIncomingMissing() {
        try (TraceScope scope = manager.start(null)) {
            assertThat(MDC.get("traceId")).isNotBlank().hasSize(32);
        }
    }

    @Test
    void shouldIgnoreIllegalIncomingAndGenerate() {
        // 含换行 / 空格等非法字符，视为不可信，忽略并兜底生成
        try (TraceScope scope = manager.start("bad trace\nid")) {
            assertThat(MDC.get("traceId")).matches("[a-f0-9]{32}");
        }
    }

    @Test
    void shouldTruncateOverlongIncoming() {
        String longId = "a".repeat(300);
        try (TraceScope scope = manager.start(longId)) {
            assertThat(MDC.get("traceId")).hasSize(256);
        }
    }

    @Test
    void shouldRestorePreviousMdcValueOnClose() {
        MDC.put("traceId", "host-trace");
        MDC.put("spanId", "host-span");
        try (TraceScope scope = manager.start("incoming-1")) {
            assertThat(MDC.get("traceId")).isEqualTo("incoming-1");
        }
        // 必须恢复宿主旧值，而不是 remove 或 clear
        assertThat(MDC.get("traceId")).isEqualTo("host-trace");
        assertThat(MDC.get("spanId")).isEqualTo("host-span");
    }

    @Test
    void shouldReuseExistingMdcWhenConfigured() {
        TraceContextManager reuseManager =
                new TraceContextManager(TraceConfig.builder().useProjectTraceId(true).build());
        MDC.put("traceId", "existing-from-host");
        try (TraceScope scope = reuseManager.start(null)) {
            assertThat(MDC.get("traceId")).isEqualTo("existing-from-host");
        }
    }

    @Test
    void shouldNotReuseExistingMdcByDefault() {
        MDC.put("traceId", "existing-from-host");
        try (TraceScope scope = manager.start(null)) {
            assertThat(MDC.get("traceId")).isNotEqualTo("existing-from-host");
        }
    }
}
