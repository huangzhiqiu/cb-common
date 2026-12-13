package com.cb.common.log.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * HTTP 请求级访问日志：方法 / URI / query / 状态码 / 耗时 / 客户端 IP，慢请求升级为 WARN。
 * 位于 {@link TraceIdFilter} 之后，因此日志中可直接带出 MDC 的 traceId。
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class HttpAccessLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger("HTTP_ACCESS");

    private final long slowThresholdMs;

    public HttpAccessLogFilter(long slowThresholdMs) {
        this.slowThresholdMs = slowThresholdMs;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long cost = System.currentTimeMillis() - start;
            String query = request.getQueryString();
            String uri = query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query;
            String ip = resolveClientIp(request);
            if (cost >= slowThresholdMs) {
                log.warn("HTTP {} {} status={} cost={}ms ip={} [SLOW]",
                        request.getMethod(), uri, response.getStatus(), cost, ip);
            } else {
                log.info("HTTP {} {} status={} cost={}ms ip={}",
                        request.getMethod(), uri, response.getStatus(), cost, ip);
            }
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(',');
            return comma > 0 ? ip.substring(0, comma).trim() : ip.trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isBlank()) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }
}
