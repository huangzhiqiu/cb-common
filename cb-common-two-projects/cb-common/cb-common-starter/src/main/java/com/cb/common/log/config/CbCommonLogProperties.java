package com.cb.common.log.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * cb-common 日志 / 链路配置，前缀 {@code cb.common.log}。
 *
 * <p>访问器由 Lombok 生成：布尔原始类型字段生成 {@code isXxx()}，其余生成 {@code getXxx()}；
 * 绑定走 JavaBean 无参构造 + setter，字段默认值保留。</p>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "cb.common.log")
public class CbCommonLogProperties {

    /** 总开关。 */
    private boolean enabled = true;

    private Trace trace = new Trace();
    private Http http = new Http();
    private Service service = new Service();
    private Websocket websocket = new Websocket();

    @Getter
    @Setter
    public static class Trace {
        private boolean enabled = true;
        private String headerName = "X-Trace-Id";
        private String mdcKey = "traceId";
        private String spanIdKey = "spanId";
        private boolean responseHeader = true;
        private boolean useProjectTraceId = false;
        private int maxLength = 256;
    }

    @Getter
    @Setter
    public static class Http {
        private boolean enabled = true;
        private boolean logRequest = true;
        private long slowThresholdMs = 1000;
        private boolean maskSensitive = true;
    }

    @Getter
    @Setter
    public static class Service {
        private boolean enabled = true;
        private boolean logArgs = true;
        private boolean logResult = true;
        private long slowThresholdMs = 1000;
    }

    @Getter
    @Setter
    public static class Websocket {
        private boolean enabled = true;
        private boolean logPayload = true;
        private int maxPayloadLength = 4096;
    }
}
