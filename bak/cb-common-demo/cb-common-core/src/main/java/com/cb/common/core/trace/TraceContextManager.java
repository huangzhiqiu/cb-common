package com.cb.common.core.trace;

import org.slf4j.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * trace 上下文管理器：解析链 + MDC 作用域编排。
 *
 * <p>解析优先级（命中即短路）：</p>
 * <ol>
 *   <li>上游请求头透传的 traceId（经正则白名单校验 + 超长截断）；</li>
 *   <li>宿主已有 MDC 中的 traceId（仅当 {@code useProjectTraceId=true}）；</li>
 *   <li>{@link TraceIdGenerator} 兜底生成（默认 32 位 UUID）。</li>
 * </ol>
 */
public class TraceContextManager {

    /** 合法 traceId 字符白名单，防止日志注入 / 非法头。 */
    private static final Pattern VALID = Pattern.compile("^[a-zA-Z0-9._-]+$");

    private final TraceConfig config;

    public TraceContextManager(TraceConfig config) {
        this.config = config;
    }

    public TraceConfig getConfig() {
        return config;
    }

    /**
     * 开启一次 trace 作用域：解析 traceId、生成 spanId 并写入 MDC。
     *
     * @param incomingTraceId 上游透传的 traceId，可为 {@code null}
     * @return 已写入 MDC 的作用域，try-with-resources 关闭时精准回滚
     */
    public TraceScope start(String incomingTraceId) {
        String traceId = resolveTraceId(incomingTraceId);
        String spanId = newSpanId();
        TraceScope scope = new TraceScope();
        scope.put(config.mdcKey(), traceId);
        scope.put(config.spanIdKey(), spanId);
        return scope;
    }

    /**
     * 仅解析 traceId（不写 MDC）。供 WebSocket 握手等场景把 traceId 放入 Session attributes。
     */
    public String resolveTraceId(String incomingTraceId) {
        String normalized = normalize(incomingTraceId);
        if (normalized != null) {
            return normalized;
        }
        if (config.useProjectTraceId()) {
            String existing = normalize(MDC.get(config.mdcKey()));
            if (existing != null) {
                return existing;
            }
        }
        return config.generator().generate();
    }

    /**
     * 校验并规范化外部传入的 traceId；非法返回 {@code null}（交由后续优先级 / 生成器处理）。
     */
    private String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty() || !VALID.matcher(value).matches()) {
            return null;
        }
        if (value.length() > config.maxLength()) {
            value = value.substring(0, config.maxLength());
        }
        return value;
    }

    private String newSpanId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
