package com.github.mrbox.logtracing.core.consts;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 追踪ID键名配置类
 * 用于存储和访问追踪ID在不同场景下的键名
 *
 * @author Zwk
 */
public class TraceConst {

    /**
     * 默认的MDC trace id键名
     */
    public static final String DEFAULT_MDC_TRACE_ID = "traceId";

    /**
     * 默认的HTTP header trace id键名
     */
    public static final String DEFAULT_HTTP_HEADER_TRACE_ID = "X-TraceId";

    /**
     * 默认的MQ header trace id键名
     */
    public static final String DEFAULT_MQ_HEADER_TRACE_ID = "mdc-trace-id";

    /**
     * 当前使用的MDC trace id键名（可配置）
     */
    private static String mdcTraceId = DEFAULT_MDC_TRACE_ID;

    /**
     * 当前使用的HTTP header trace id键名（可配置）
     */
    private static String httpHeaderTraceId = DEFAULT_HTTP_HEADER_TRACE_ID;

    /**
     * 当前使用的MQ header trace id键名（可配置）
     */
    private static String mqHeaderTraceId = DEFAULT_MQ_HEADER_TRACE_ID;

    /**
     * 用于标记是否已经初始化，防止运行时修改配置
     */
    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * 初始化配置，只能调用一次
     */
    public static void initialize(String mdcTraceId, String httpHeaderTraceId, String mqHeaderTraceId) {
        if (initialized.compareAndSet(false, true)) {
            TraceConst.mdcTraceId = mdcTraceId != null ? mdcTraceId : DEFAULT_MDC_TRACE_ID;
            TraceConst.httpHeaderTraceId = httpHeaderTraceId != null ? httpHeaderTraceId : DEFAULT_HTTP_HEADER_TRACE_ID;
            TraceConst.mqHeaderTraceId = mqHeaderTraceId != null ? mqHeaderTraceId : DEFAULT_MQ_HEADER_TRACE_ID;
        } else {
            throw new IllegalStateException("属性配置错误：不能重复初始化");
        }
    }

    /**
     * 获取MDC中的trace id键名
     */
    public static String getMdcTraceId() {
        return mdcTraceId;
    }


    /**
     * 获取HTTP请求头、响应头中的trace id键名
     */
    public static String getHttpHeaderTraceId() {
        return httpHeaderTraceId;
    }


    /**
     * 获取MQ消息header中的trace id键名
     */
    public static String getMqHeaderTraceId() {
        return mqHeaderTraceId;
    }

    private TraceConst() {
        // 工具类，禁止实例化
    }
}
