package com.github.mrbox.logtracing.core.interceptor;

import com.github.mrbox.logtracing.core.consts.TraceConst;
import com.github.mrbox.logtracing.core.generator.TraceIdGeneratorHolder;
import com.github.mrbox.logtracing.core.util.TraceUtils;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.regex.Pattern;


/**
 *
 * Web请求拦截器
 * 用于处理Web请求中的链路追踪信息
 * 该拦截器要尽可能晚执行，以覆盖其他拦截器生成的MDC和响应头中的traceId
 *
 * @author Zwk
 */
public class WebServiceInterceptor implements WebMvcConfigurer, HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebServiceInterceptor.class);

    /**
     * traceId 格式验证正则表达式
     * 允许：字母、数字、中划线、下划线、点号
     * 支持 UUID 格式和 SkyWalking 三段式格式
     */
    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+$");

    /**
     * Web拦截器配置
     */
    private final WebInterceptorConfig config;

    /**
     * 构造函数
     *
     * @param config Web拦截器配置，如果为null则使用默认配置
     */
    public WebServiceInterceptor(WebInterceptorConfig config) {
        this.config = config != null ? config : WebInterceptorConfig.defaultConfig();
    }

    /**
     * 无参构造函数，使用默认配置
     */
    public WebServiceInterceptor() {
        this(null);
    }

    /**
     * 向Spring MVC注册当前拦截器
     * 配置拦截器拦截所有请求路径
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this)
                .addPathPatterns("/**");
    }

    /**
     * 请求处理前的操作
     * <pre>
     * 主要功能：
     * 1. 根据配置决定是否从请求头中获取追踪ID
     * 2. 验证并截断超长的追踪ID
     * 3. 如果没有有效的追踪ID，则尝试从SkyWalking中获取
     * 4. 如果都没有，则生成一个新的UUID作为追踪ID
     * 5. 将追踪ID设置到响应头和MDC中，用于后续日志记录
     * </pre>
     * @param request 当前HTTP请求
     * @param response 当前HTTP响应
     * @param handler 请求处理器
     * @return true
     * @throws Exception 处理过程中可能抛出的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            String traceId = null;

            // 根据配置决定是否从请求头获取 traceId
            if (config.isAcceptHeaderTraceId()) {
                traceId = validateAndProcessTraceId(request.getHeader(TraceConst.getHttpHeaderTraceId()));
            }

            // 如果没有有效的 traceId，则生成新的
            if (traceId == null) {
                traceId = TraceIdGeneratorHolder.generate();
            }

            TraceUtils.setMDCTraceId(traceId);
            response.setHeader(TraceConst.getHttpHeaderTraceId(), traceId);

            logger.debug("添加traceId到MDC和响应头: {}", traceId);
        } catch (Exception e) {
            // 确保异常不会中断请求处理流程
            logger.error("处理traceId时发生异常", e);
        }

        return true;
    }

    /**
     * 验证并处理 traceId
     *
     * @param traceId 原始 traceId
     * @return 处理后的 traceId，如果无效则返回 null
     */
    private String validateAndProcessTraceId(String traceId) {
        if (!StringUtils.hasText(traceId)) {
            return null;
        }

        // 长度验证和截断
        String finalTraceId = truncateIfNeeded(traceId);
        // 格式验证
        if (config.isValidateTraceIdFormat() && !isValidTraceIdFormat(finalTraceId)) {
            logger.warn("TraceId 格式无效，包含非法字符。TraceId: {}", finalTraceId);
            return null;
        }

        return finalTraceId;
    }

    /**
     * 验证 traceId 格式
     *
     * @param traceId 原始 traceId
     * @return 是否有效
     */
    private boolean isValidTraceIdFormat(String traceId) {
        return TRACE_ID_PATTERN.matcher(traceId).matches();
    }

    /**
     * 如果超过最大长度则截断 traceId
     *
     * @param traceId 原始 traceId
     * @return 处理后的 traceId
     */
    private String truncateIfNeeded(String traceId) {
        int maxLength = config.getMaxTraceIdLength();

        // 如果配置为不限制长度（<= 0），直接返回
        if (maxLength <= 0) {
            return traceId;
        }

        // 检查长度
        if (traceId.length() > maxLength) {
            String truncated = traceId.substring(0, maxLength);
            // 根据配置决定是否记录警告日志
            logger.warn("TraceId 超过最大长度限制 {} 字符，已截断。原始长度: {}, 截断后: {}",
                    maxLength, traceId.length(), truncated);

            return truncated;
        }

        return traceId;
    }

    /**
     * 请求完成后清理MDC中的追踪ID
     *
     * @param request 当前HTTP请求
     * @param response 当前HTTP响应
     * @param handler 请求处理器
     * @param ex 处理过程中可能抛出的异常
     * @throws Exception 清理过程中可能抛出的异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        TraceUtils.removeMDCTraceId();
    }

    /**
     * Web拦截器配置
     */
    @Getter
    public static class WebInterceptorConfig {
        private final boolean acceptHeaderTraceId;
        private final int maxTraceIdLength;
        private final boolean validateTraceIdFormat;

        public WebInterceptorConfig(boolean acceptHeaderTraceId, int maxTraceIdLength, boolean validateTraceIdFormat) {
            this.acceptHeaderTraceId = acceptHeaderTraceId;
            this.maxTraceIdLength = maxTraceIdLength;
            this.validateTraceIdFormat = validateTraceIdFormat;
        }

        public static WebInterceptorConfig defaultConfig() {
            return new WebInterceptorConfig(true, 256, false);
        }

    }
}
