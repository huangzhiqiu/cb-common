package com.cb.consumer.ws;

import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * 消费者最朴素的回显 Handler；外层由 cb-common 的 WsTraceHandlerDecorator 包装以获得消息级 trace。
 */
public class DemoWebSocketHandler extends TextWebSocketHandler {

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        session.sendMessage(new TextMessage("consumer received: " + message.getPayload()));
    }
}
