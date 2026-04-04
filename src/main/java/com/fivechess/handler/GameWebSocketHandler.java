package com.fivechess.handler;

import com.fivechess.entity.User;
import com.fivechess.model.Message;
import com.fivechess.service.GameService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

@Component
@Slf4j
public class GameWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private GameService gameService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, String> sessionUsers = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket连接已建立: {}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        JsonNode jsonNode = objectMapper.readTree(payload);
        String type = jsonNode.get("type").asText();
        String username = jsonNode.has("username") ? jsonNode.get("username").asText() : null;

        switch (type) {
            case "LOGIN":
                handleLogin(session, username);
                break;
            case "GET_ROOMS":
                handleGetRooms(session, username);
                break;
            case "JOIN_ROOM":
                int roomId = jsonNode.get("roomId").asInt();
                handleJoinRoom(session, username, roomId);
                break;
            case "LEAVE_ROOM":
                roomId = jsonNode.get("roomId").asInt();
                handleLeaveRoom(session, username, roomId);
                break;
            case "MOVE":
                roomId = jsonNode.get("roomId").asInt();
                int x = jsonNode.get("x").asInt();
                int y = jsonNode.get("y").asInt();
                handleMove(session, username, roomId, x, y);
                break;
            case "CHAT":
                String content = jsonNode.get("content").asText();
                handleChat(session, username, content);
                break;
            case "GET_ONLINE_USERS":
                handleGetOnlineUsers(session, username);
                break;
        }
    }

    private void handleLogin(WebSocketSession session, String username) {
        User user = gameService.loginOrRegister(username);
        sessionUsers.put(session.getId(), username);
        gameService.addSession(username, session);
        gameService.sendToUser(username, new Message("LOGIN_SUCCESS", username, user));
        gameService.sendToUser(username, new Message("ROOM_LIST", null, gameService.getRoomList()));
        gameService.sendToUser(username, new Message("ONLINE_USERS", null, gameService.getOnlineUsers()));
    }

    private void handleGetRooms(WebSocketSession session, String username) {
        gameService.sendToUser(username, new Message("ROOM_LIST", null, gameService.getRoomList()));
    }

    private void handleJoinRoom(WebSocketSession session, String username, int roomId) {
        gameService.joinRoom(username, roomId);
    }

    private void handleLeaveRoom(WebSocketSession session, String username, int roomId) {
        gameService.leaveRoom(username, roomId);
    }

    private void handleMove(WebSocketSession session, String username, int roomId, int x, int y) {
        gameService.makeMove(username, roomId, x, y);
    }

    private void handleChat(WebSocketSession session, String username, String content) {
        gameService.sendMessage(username, content);
    }

    private void handleGetOnlineUsers(WebSocketSession session, String username) {
        gameService.sendToUser(username, new Message("ONLINE_USERS", null, gameService.getOnlineUsers()));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String username = sessionUsers.get(session.getId());
        if (username != null) {
            gameService.removeSession(username);
            sessionUsers.remove(session.getId());
        }
        log.info("WebSocket连接已关闭: {}", session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误: {}", exception.getMessage());
    }
}
