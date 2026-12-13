package com.cb.common.log.websocket;

import com.cb.common.log.core.TraceContextManager;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手拦截器：握手本质是一次 HTTP 请求，复用 trace 解析链，
 * 把 traceId 放入 Session attributes（随连接存活），并回写响应头。
 */
public class WsTraceHandshakeInterceptor implements HandshakeInterceptor {

    /** Session attributes 中存放 traceId 的 key。 */
    public static final String TRACE_ID_ATTR = "cb.traceId";

    private final TraceContextManager manager;
    private final String headerName;

    public WsTraceHandshakeInterceptor(TraceContextManager manager, String headerName) {
        this.manager = manager;
        this.headerName = headerName;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String incoming = request.getHeaders().getFirst(headerName);
        String traceId = manager.resolveTraceId(incoming);
        attributes.put(TRACE_ID_ATTR, traceId);
        response.getHeaders().add(headerName, traceId);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // no-op
    }
}
