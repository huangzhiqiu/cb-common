package com.cb.common.log.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * cb-common 日志 / 链路配置，前缀 {@code cb.common.log}。
 */
@ConfigurationProperties(prefix = "cb.common.log")
public class CbCommonLogProperties {

    /** 总开关。 */
    private boolean enabled = true;

    private Trace trace = new Trace();
    private Http http = new Http();
    private Service service = new Service();
    private Websocket websocket = new Websocket();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Trace getTrace() { return trace; }
    public void setTrace(Trace trace) { this.trace = trace; }
    public Http getHttp() { return http; }
    public void setHttp(Http http) { this.http = http; }
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    public Websocket getWebsocket() { return websocket; }
    public void setWebsocket(Websocket websocket) { this.websocket = websocket; }

    public static class Trace {
        private boolean enabled = true;
        private String headerName = "X-Trace-Id";
        private String mdcKey = "traceId";
        private String spanIdKey = "spanId";
        private boolean responseHeader = true;
        private boolean useProjectTraceId = false;
        private int maxLength = 256;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getHeaderName() { return headerName; }
        public void setHeaderName(String headerName) { this.headerName = headerName; }
        public String getMdcKey() { return mdcKey; }
        public void setMdcKey(String mdcKey) { this.mdcKey = mdcKey; }
        public String getSpanIdKey() { return spanIdKey; }
        public void setSpanIdKey(String spanIdKey) { this.spanIdKey = spanIdKey; }
        public boolean isResponseHeader() { return responseHeader; }
        public void setResponseHeader(boolean responseHeader) { this.responseHeader = responseHeader; }
        public boolean isUseProjectTraceId() { return useProjectTraceId; }
        public void setUseProjectTraceId(boolean useProjectTraceId) { this.useProjectTraceId = useProjectTraceId; }
        public int getMaxLength() { return maxLength; }
        public void setMaxLength(int maxLength) { this.maxLength = maxLength; }
    }

    public static class Http {
        private boolean enabled = true;
        private boolean logRequest = true;
        private long slowThresholdMs = 1000;
        private boolean maskSensitive = true;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isLogRequest() { return logRequest; }
        public void setLogRequest(boolean logRequest) { this.logRequest = logRequest; }
        public long getSlowThresholdMs() { return slowThresholdMs; }
        public void setSlowThresholdMs(long slowThresholdMs) { this.slowThresholdMs = slowThresholdMs; }
        public boolean isMaskSensitive() { return maskSensitive; }
        public void setMaskSensitive(boolean maskSensitive) { this.maskSensitive = maskSensitive; }
    }

    public static class Service {
        private boolean enabled = true;
        private boolean logArgs = true;
        private boolean logResult = true;
        private long slowThresholdMs = 1000;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isLogArgs() { return logArgs; }
        public void setLogArgs(boolean logArgs) { this.logArgs = logArgs; }
        public boolean isLogResult() { return logResult; }
        public void setLogResult(boolean logResult) { this.logResult = logResult; }
        public long getSlowThresholdMs() { return slowThresholdMs; }
        public void setSlowThresholdMs(long slowThresholdMs) { this.slowThresholdMs = slowThresholdMs; }
    }

    public static class Websocket {
        private boolean enabled = true;
        private boolean logPayload = true;
        private int maxPayloadLength = 4096;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isLogPayload() { return logPayload; }
        public void setLogPayload(boolean logPayload) { this.logPayload = logPayload; }
        public int getMaxPayloadLength() { return maxPayloadLength; }
        public void setMaxPayloadLength(int maxPayloadLength) { this.maxPayloadLength = maxPayloadLength; }
    }
}
