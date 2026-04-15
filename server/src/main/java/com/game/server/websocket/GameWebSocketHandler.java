package com.game.server.websocket;

import com.game.common.constant.MessageType;
import com.game.common.dto.GameMessage;
import com.game.common.util.JsonUtil;
import com.game.server.manager.SessionManager;
import com.game.server.service.MessageHandlerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameWebSocketHandler extends TextWebSocketHandler {
    
    private final SessionManager sessionManager;
    private final MessageHandlerService messageHandlerService;
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket连接建立 - sessionId: {}", session.getId());
        sessionManager.addSession(session, null);
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("收到消息: {}", payload);
        
        try {
            GameMessage<?> gameMessage = JsonUtil.fromJson(payload, GameMessage.class);
            if (gameMessage == null) {
                log.error("消息解析失败: {}", payload);
                return;
            }
            
            messageHandlerService.handleMessage(session, gameMessage, payload);
            
        } catch (Exception e) {
            log.error("处理消息异常: {}", e.getMessage(), e);
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket连接关闭 - sessionId: {}, status: {}", session.getId(), status);
        
        try {
            messageHandlerService.handleDisconnect(session);
        } catch (Exception e) {
            log.error("处理断开连接异常: {}", e.getMessage(), e);
        }
        
        sessionManager.removeSession(session);
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误 - sessionId: {}", session.getId(), exception);
    }
}
