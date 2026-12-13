package com.cb.common.log.websocket;

import com.cb.common.log.support.LogFormatters;
import com.cb.common.log.core.TraceContextManager;
import com.cb.common.log.core.TraceScope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;

/**
 * WebSocket 消息级 trace 装饰器。
 *
 * <p>长连接多消息复用同一 Session、消息在独立线程池处理，不继承握手线程的 MDC，
 * 因此在连接建立 / 每条消息 / 关闭 / 异常时，从 Session attributes 取连接级 traceId，
 * 用 {@link TraceScope} 重新建立 MDC（每条消息生成新 spanId），结束后精准回滚。</p>
 */
public class WsTraceHandlerDecorator extends WebSocketHandlerDecorator {

    private static final Logger log = LoggerFactory.getLogger("WS_LOG");

    private final TraceContextManager manager;
    private final boolean logPayload;
    private final int maxPayloadLength;

    public WsTraceHandlerDecorator(WebSocketHandler delegate, TraceContextManager manager,
                                   boolean logPayload, int maxPayloadLength) {
        super(delegate);
        this.manager = manager;
        this.logPayload = logPayload;
        this.maxPayloadLength = maxPayloadLength;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String traceId = traceId(session);
        try (TraceScope scope = manager.start(traceId)) {
            log.info("[WS] 连接建立 sessionId={} remote={} traceId={}",
                    session.getId(), session.getRemoteAddress(), traceId);
            super.afterConnectionEstablished(session);
        }
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        String traceId = traceId(session);
        try (TraceScope scope = manager.start(traceId)) {
            if (logPayload && message instanceof TextMessage textMessage) {
                log.info("[WS] 入站 sessionId={} payload={}",
                        session.getId(), LogFormatters.truncate(textMessage.getPayload(), maxPayloadLength));
            } else {
                log.info("[WS] 入站 sessionId={} type={}",
                        session.getId(), message.getClass().getSimpleName());
            }
            super.handleMessage(session, message);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String traceId = traceId(session);
        try (TraceScope scope = manager.start(traceId)) {
            log.error("[WS] 传输异常 sessionId={} ex={}: {}",
                    session.getId(), exception.getClass().getSimpleName(), exception.getMessage());
            super.handleTransportError(session, exception);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        String traceId = traceId(session);
        try (TraceScope scope = manager.start(traceId)) {
            log.info("[WS] 连接关闭 sessionId={} status={} traceId={}",
                    session.getId(), closeStatus, traceId);
            super.afterConnectionClosed(session, closeStatus);
        }
    }

    private String traceId(WebSocketSession session) {
        Object value = session.getAttributes().get(WsTraceHandshakeInterceptor.TRACE_ID_ATTR);
        return value == null ? null : value.toString();
    }
}
