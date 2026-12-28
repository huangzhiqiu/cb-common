package com.cb.common.log.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * cb-common 日志 / 链路配置，前缀 {@code cb.common.log}。
 *
 * <p>访问器由 Lombok 生成：布尔原始类型字段生成 {@code isXxx()}，其余生成 {@code getXxx()}；
 * 绑定走 JavaBean 无参构造 + setter，字段默认值保留。</p>
 *
 * <p>字段级 Javadoc 会被 spring-boot-configuration-processor 抽取为配置元数据 description，
 * 因此字段注释使用纯文本，不内嵌 HTML / {@code {@code}} 标签。</p>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "cb.common.log")
public class CbCommonLogProperties {

    /** 是否启用 cb-common 日志与链路自动装配总开关；设为 false 时所有能力均不装配。 */
    private boolean enabled = true;

    /** traceId / spanId 链路追踪相关配置。 */
    private Trace trace = new Trace();

    /** HTTP 请求级访问日志相关配置。 */
    private Http http = new Http();

    /** Controller 层日志切面相关配置。 */
    private Controller controller = new Controller();

    /** Service 层日志切面相关配置。 */
    private Service service = new Service();

    /** WebSocket 消息级日志与 trace 透传相关配置。 */
    private Websocket websocket = new Websocket();

    /** traceId / spanId 链路追踪配置。 */
    @Getter
    @Setter
    public static class Trace {

        /** 是否启用 traceId 解析、MDC 写入与响应头回写。 */
        private boolean enabled = true;

        /** 上游透传 traceId 以及向响应头回写时使用的 HTTP 头名称。 */
        private String headerName = "X-Trace-Id";

        /** Mapped Diagnostic Context 中存放 traceId 的键名，日志 pattern 通过 %X{traceId} 引用。 */
        private String mdcKey = "traceId";

        /** MDC 中存放当前调用跨度 spanId 的键名。 */
        private String spanIdKey = "spanId";

        /** 是否把解析或生成的 traceId 通过响应头回写给调用方。 */
        private boolean responseHeader = true;

        /** 上游请求头缺失时，是否优先复用宿主应用已写入 MDC 的 traceId；默认 false，由本组件独立生成。 */
        private boolean useProjectTraceId = false;

        /** 透传 traceId 允许的最大字符长度，超出部分截断，用于防范超长头注入。 */
        private int maxLength = 256;
    }

    /** HTTP 访问日志 Filter 配置。 */
    @Getter
    @Setter
    public static class Http {

        /** 是否注册 HTTP 访问日志过滤器 HttpAccessLogFilter。 */
        private boolean enabled = true;

        /** 是否在访问日志中记录请求 query 与请求体；该开关为预留项，当前版本访问日志固定记录 URI 与 query。 */
        private boolean logRequest = true;

        /** 慢请求判定阈值，单位毫秒；请求耗时大于等于该值时访问日志以 WARN 级别输出。 */
        private long slowThresholdMs = 1000;

        /** 是否对 password、token 等敏感字段脱敏后再输出；该开关为预留项，脱敏逻辑在后续版本接入。 */
        private boolean maskSensitive = true;
    }

    /** Controller 层日志切面配置。 */
    @Getter
    @Setter
    public static class Controller {

        /** 是否注册 ControllerLogAspect 切面；默认开启，缺失 AspectJ 依赖时该能力整体不装配。 */
        private boolean enabled = true;
    }

    /** Service 层日志切面配置。 */
    @Getter
    @Setter
    public static class Service {

        /** 是否注册 ServiceLogAspect 切面；默认开启，缺失 AspectJ 依赖时该能力整体不装配。 */
        private boolean enabled = true;

        /** 是否记录 Service 方法入参；该开关为预留项，当前由方法上的 @LogOperation 注解决定。 */
        private boolean logArgs = true;

        /** 是否记录 Service 方法返回值；该开关为预留项，当前由方法上的 @LogOperation 注解决定。 */
        private boolean logResult = true;

        /** 慢 Service 方法判定阈值，单位毫秒；该阈值为预留项，当前版本尚未接入切面耗时告警。 */
        private long slowThresholdMs = 1000;
    }

    /** WebSocket 日志与链路配置。 */
    @Getter
    @Setter
    public static class Websocket {

        /** 是否装配 WebSocket 握手拦截器与消息级 trace 能力。 */
        private boolean enabled = true;

        /** 是否记录 WebSocket 入站 / 出站消息载荷；关闭后仅记录连接生命周期与元信息。 */
        private boolean logPayload = true;

        /** 单条 WebSocket 消息载荷记录的最大字符长度，超出部分截断，避免大消息刷爆日志。 */
        private int maxPayloadLength = 4096;
    }
}
