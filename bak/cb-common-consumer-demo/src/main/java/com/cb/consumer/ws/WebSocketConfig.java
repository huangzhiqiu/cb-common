package com.cb.consumer.ws;

import com.cb.common.core.trace.TraceContextManager;
import com.cb.common.websocket.WsTraceHandlerDecorator;
import com.cb.common.websocket.WsTraceHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 消费者自己的 WebSocket 配置：注册业务端点 /ws/consumer。
 *
 * <p>starter 只提供通用的握手拦截器与消息装饰器（不替业务注册端点），
 * 消费者把它们套到自己的 Handler 上即可获得连接级 / 消息级 traceId。</p>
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

        registry.addHandler(decorated, "/ws/consumer")
                .addInterceptors(handshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
