package com.cb.common.web;

import com.cb.common.core.trace.TraceContextManager;
import com.cb.common.core.trace.TraceScope;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 最高优先级 Filter：在最外层建立 traceId / MDC，并把 traceId 回写响应头。
 * 只处理 REQUEST dispatch，避免 FORWARD / INCLUDE / ERROR 重复建立上下文。
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TraceIdFilter extends OncePerRequestFilter {

    private final TraceContextManager manager;
    private final boolean responseHeader;
    private final String headerName;

    public TraceIdFilter(TraceContextManager manager, boolean responseHeader, String headerName) {
        this.manager = manager;
        this.responseHeader = responseHeader;
        this.headerName = headerName;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (request.getDispatcherType() != DispatcherType.REQUEST) {
            chain.doFilter(request, response);
            return;
        }
        try (TraceScope scope = manager.start(request.getHeader(headerName))) {
            String traceId = scope.get(manager.getConfig().mdcKey());
            if (responseHeader) {
                response.setHeader(headerName, traceId);
            }
            chain.doFilter(request, response);
        }
    }
}
