package com.github.mrbox.logtracing.core.interceptor;

import com.github.mrbox.logtracing.core.consts.TraceConst;
import com.github.mrbox.logtracing.core.util.TraceUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 *
 * Feign请求拦截器
 * 用于在Feign客户端发起的HTTP请求中传递链路追踪信息
 * 该拦截器要尽可能晚执行，以覆盖template.header中的traceId（如果已被设置）
 *
 * @author Zwk
 */
public class FeignInterceptor implements RequestInterceptor {

    /**
     * 拦截Feign请求并添加追踪ID
     *
     * @param template Feign请求模板
     */
    @Override
    public void apply(RequestTemplate template) {
        template.header(TraceConst.getHttpHeaderTraceId(), TraceUtils.getOrGenerateMDCTraceId());
    }
}
