package com.cb.sample.ws;

import com.cb.common.core.trace.TraceContextManager;
import com.cb.common.websocket.WsTraceHandlerDecorator;
import com.cb.common.websocket.WsTraceHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 注册 /ws/demo：握手拦截器负责连接级 traceId，装饰器负责每条消息的 MDC 与日志。
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final WsTraceHandshakeInterceptor handshakeInterceptor;
    private final TraceContextManager traceContextManager;

    public WebSocketConfig(WsTraceHandshakeInterceptor handshakeInterceptor,
                           TraceContextManager traceContextManager) {
        this.handshakeInterceptor = handshakeInterceptor;
        this.traceContextManager = traceContextManager;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        DemoWebSocketHandler rawHandler = new DemoWebSocketHandler();
        WsTraceHandlerDecorator decorated = new WsTraceHandlerDecorator(
                rawHandler, traceContextManager, true, 4096);

        registry.addHandler(decorated, "/ws/demo")
                .addInterceptors(handshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
