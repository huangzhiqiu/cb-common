package com.cb.common.core.trace;

/**
 * trace 核心配置（与 Spring 解耦，由 starter 层的 Properties 转换而来）。
 *
 * @param headerName          上游透传 / 响应回写的请求头名
 * @param mdcKey              traceId 在 MDC 中的 key
 * @param spanIdKey           spanId 在 MDC 中的 key
 * @param responseHeader      是否把 traceId 回写到响应头
 * @param useProjectTraceId   上游请求头缺失时，是否复用宿主已有 MDC traceId
 * @param maxLength           透传 traceId 的最大长度（超长截断）
 * @param generator           兜底生成器
 */
public record TraceConfig(
        String headerName,
        String mdcKey,
        String spanIdKey,
        boolean responseHeader,
        boolean useProjectTraceId,
        int maxLength,
        TraceIdGenerator generator) {

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String headerName = "X-Trace-Id";
        private String mdcKey = "traceId";
        private String spanIdKey = "spanId";
        private boolean responseHeader = true;
        private boolean useProjectTraceId = false;
        private int maxLength = 256;
        private TraceIdGenerator generator = new UuidTraceIdGenerator();

        public Builder headerName(String v) { this.headerName = v; return this; }
        public Builder mdcKey(String v) { this.mdcKey = v; return this; }
        public Builder spanIdKey(String v) { this.spanIdKey = v; return this; }
        public Builder responseHeader(boolean v) { this.responseHeader = v; return this; }
        public Builder useProjectTraceId(boolean v) { this.useProjectTraceId = v; return this; }
        public Builder maxLength(int v) { this.maxLength = v; return this; }
        public Builder generator(TraceIdGenerator v) { this.generator = v; return this; }

        public TraceConfig build() {
            return new TraceConfig(headerName, mdcKey, spanIdKey, responseHeader,
                    useProjectTraceId, maxLength, generator);
        }
    }
}
