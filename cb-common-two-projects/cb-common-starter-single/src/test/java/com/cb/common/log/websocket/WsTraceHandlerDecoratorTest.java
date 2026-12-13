package com.cb.common.log.websocket;

import com.cb.common.log.core.TraceConfig;
import com.cb.common.log.core.TraceContextManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * WsTraceHandlerDecorator：连接建立时从 Session attributes 取 traceId 建 MDC，结束后清理。
 */
class WsTraceHandlerDecoratorTest {

    private final TraceContextManager manager =
            new TraceContextManager(TraceConfig.builder().build());

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void shouldEstablishConnectionWithTraceAndCleanMdc() throws Exception {
        WebSocketHandler delegate = mock(WebSocketHandler.class);
        WsTraceHandlerDecorator decorator =
                new WsTraceHandlerDecorator(delegate, manager, true, 4096);

        WebSocketSession session = mock(WebSocketSession.class);
        Map<String, Object> attributes = new HashMap<>();
        attributes.put(WsTraceHandshakeInterceptor.TRACE_ID_ATTR, "ws-trace-1");
        when(session.getAttributes()).thenReturn(attributes);
        when(session.getId()).thenReturn("sess-1");
        when(session.getRemoteAddress()).thenReturn(new InetSocketAddress("127.0.0.1", 12345));

        decorator.afterConnectionEstablished(session);

        verify(delegate).afterConnectionEstablished(session);
        // 方法返回后作用域关闭，MDC 被精准清理
        assertThat(MDC.get("traceId")).isNull();
    }
}
