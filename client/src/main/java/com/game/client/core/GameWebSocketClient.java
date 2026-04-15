package com.game.client.core;

import com.game.client.ui.GameCallback;
import com.game.common.constant.MessageType;
import com.game.common.dto.*;
import com.game.common.entity.User;
import com.game.common.util.JsonUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class GameWebSocketClient extends WebSocketClient {
    
    private static GameWebSocketClient instance;
    
    @Getter
    private User currentUser;
    
    @Getter
    @Setter
    private GameCallback callback;
    
    @Getter
    private boolean connected = false;
    
    @Getter
    private final List<UserDto> onlineUsers = new ArrayList<>();
    
    @Getter
    private final List<RoomDto> rooms = new ArrayList<>();
    
    private GameWebSocketClient(URI serverUri) {
        super(serverUri);
    }
    
    public static GameWebSocketClient getInstance() {
        if (instance == null) {
            try {
                String serverUrl = "ws://localhost:8080/ws/game";
                instance = new GameWebSocketClient(new URI(serverUrl));
            } catch (Exception e) {
                log.error("创建WebSocket客户端失败", e);
            }
        }
        return instance;
    }
    
    @Override
    public void onOpen(ServerHandshake handshakedata) {
        log.info("WebSocket连接已建立");
        connected = true;
    }
    
    @Override
    public void onMessage(String message) {
        log.debug("收到消息: {}", message);
        handleMessage(message);
    }
    
    @Override
    public void onClose(int code, String reason, boolean remote) {
        log.info("WebSocket连接已关闭: code={}, reason={}, remote={}", code, reason, remote);
        connected = false;
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onDisconnect());
        }
    }
    
    @Override
    public void onError(Exception ex) {
        log.error("WebSocket错误", ex);
        connected = false;
    }
    
    private void handleMessage(String json) {
        try {
            GameMessage<?> message = JsonUtil.fromJson(json, GameMessage.class);
            if (message == null || message.getType() == null) {
                log.warn("无法解析消息: {}", json);
                return;
            }
            
            MessageType type = message.getType();
            log.debug("处理消息类型: {}", type);
            
            switch (type) {
                case LOGIN_SUCCESS -> handleLoginSuccess(json);
                case LOGIN_FAILED -> handleLoginFailed(json);
                case USER_LIST -> handleUserList(json);
                case ROOM_LIST -> handleRoomList(json);
                case ROOM_PLAYER_UPDATE -> handleRoomUpdate(json);
                case ROOM_WATCH_ENTER -> handleWatchEnter(json);
                case ROOM_WATCHER_LIST -> handleWatcherList(json);
                case GAME_READY -> handleGameReady(json);
                case GAME_START -> handleGameStart();
                case GAME_MOVE -> handleGameMove(json);
                case GAME_OVER -> handleGameOver(json);
                case GAME_REGRET_REQUEST -> handleRegretRequest(json);
                case GAME_REGRET_RESPONSE -> handleRegretResponse(json);
                case CHAT_ROOM -> handleRoomChat(json);
                case CHAT_PUBLIC -> handlePublicChat(json);
                case SERVER_ERROR -> log.error("服务器错误: {}", message.getPayload());
                default -> log.debug("未处理的消息类型: {}", type);
            }
            
        } catch (Exception e) {
            log.error("处理消息异常", e);
        }
    }
    
    private void handleLoginSuccess(String json) {
        GameMessage<LoginResponse> message = JsonUtil.parseMessage(json, LoginResponse.class);
        if (message == null || message.getPayload() == null) return;
        
        LoginResponse response = message.getPayload();
        UserDto userDto = response.getUser();
        
        currentUser = User.builder()
                .name(userDto.getName())
                .fileName(userDto.getFileName())
                .winNum(userDto.getWinNum())
                .loseNum(userDto.getLoseNum())
                .tiedNum(userDto.getTiedNum())
                .build();
        
        log.info("登录成功: {}", currentUser.getName());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onLoginSuccess(currentUser));
        }
    }
    
    private void handleLoginFailed(String json) {
        GameMessage<LoginResponse> message = JsonUtil.parseMessage(json, LoginResponse.class);
        String errorMsg = message != null && message.getPayload() != null 
                ? message.getPayload().getMessage() : "登录失败";
        
        log.warn("登录失败: {}", errorMsg);
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onLoginFailed(errorMsg));
        }
    }
    
    private void handleUserList(String json) {
        GameMessage<UserListDto> message = JsonUtil.parseMessage(json, UserListDto.class);
        if (message == null || message.getPayload() == null) return;
        
        onlineUsers.clear();
        if (message.getPayload().getUsers() != null) {
            onlineUsers.addAll(message.getPayload().getUsers());
        }
        
        log.debug("在线用户列表: {} 人", onlineUsers.size());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onUserListUpdate(onlineUsers));
        }
    }
    
    private void handleRoomList(String json) {
        GameMessage<RoomListDto> message = JsonUtil.parseMessage(json, RoomListDto.class);
        if (message == null || message.getPayload() == null) return;
        
        rooms.clear();
        if (message.getPayload().getRooms() != null) {
            rooms.addAll(message.getPayload().getRooms());
        }
        
        log.debug("房间列表: {} 个房间", rooms.size());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onRoomListUpdate(rooms));
        }
    }
    
    private void handleRoomUpdate(String json) {
        GameMessage<RoomDto> message = JsonUtil.parseMessage(json, RoomDto.class);
        if (message == null || message.getPayload() == null) return;
        
        RoomDto updatedRoom = message.getPayload();
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getId() == updatedRoom.getId()) {
                rooms.set(i, updatedRoom);
                break;
            }
        }
        
        log.debug("房间更新: roomId={}", updatedRoom.getId());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onRoomUpdate(updatedRoom));
        }
    }
    
    private void handleWatchEnter(String json) {
        GameMessage<RoomDto> message = JsonUtil.parseMessage(json, RoomDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("进入观战模式: roomId={}", message.getPayload().getId());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onWatchEnter(message.getPayload()));
        }
    }
    
    private void handleWatcherList(String json) {
        GameMessage<WatcherListDto> message = JsonUtil.parseMessage(json, WatcherListDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("观战者列表更新: roomId={}", message.getPayload().getRoomId());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onWatcherListUpdate(message.getPayload()));
        }
    }
    
    private void handleGameReady(String json) {
        GameMessage<GameReadyDto> message = JsonUtil.parseMessage(json, GameReadyDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("准备状态更新: roomId={}, isLeft={}, ready={}", 
                message.getPayload().getRoomId(), 
                message.getPayload().isLeft(),
                message.getPayload().isReady());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onGameReady(message.getPayload()));
        }
    }
    
    private void handleGameStart() {
        log.info("游戏开始");
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onGameStart());
        }
    }
    
    private void handleGameMove(String json) {
        GameMessage<GameMoveDto> message = JsonUtil.parseMessage(json, GameMoveDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("落子: x={}, y={}", message.getPayload().getX(), message.getPayload().getY());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onGameMove(message.getPayload()));
        }
    }
    
    private void handleGameOver(String json) {
        GameMessage<GameOverDto> message = JsonUtil.parseMessage(json, GameOverDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.info("游戏结束: 左边获胜={}", message.getPayload().isLeftWinner());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onGameOver(message.getPayload()));
        }
    }
    
    private void handleRegretRequest(String json) {
        GameMessage<RegretRequest> message = JsonUtil.parseMessage(json, RegretRequest.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("收到悔棋请求: roomId={}", message.getPayload().getRoomId());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onRegretRequest(message.getPayload()));
        }
    }
    
    private void handleRegretResponse(String json) {
        GameMessage<RegretResponse> message = JsonUtil.parseMessage(json, RegretResponse.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("收到悔棋响应: 同意={}", message.getPayload().isAgreed());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onRegretResponse(message.getPayload()));
        }
    }
    
    private void handleRoomChat(String json) {
        GameMessage<ChatMessageDto> message = JsonUtil.parseMessage(json, ChatMessageDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("房间聊天: {} - {}", message.getPayload().getSender(), message.getPayload().getContent());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onRoomChat(message.getPayload()));
        }
    }
    
    private void handlePublicChat(String json) {
        GameMessage<ChatMessageDto> message = JsonUtil.parseMessage(json, ChatMessageDto.class);
        if (message == null || message.getPayload() == null) return;
        
        log.debug("公共聊天: {} - {}", message.getPayload().getSender(), message.getPayload().getContent());
        
        if (callback != null) {
            SwingInvoke.invokeLater(() -> callback.onPublicChat(message.getPayload()));
        }
    }
    
    public void sendMessage(GameMessage<?> message) {
        if (!connected) {
            log.warn("未连接到服务器");
            return;
        }
        
        String json = JsonUtil.toJson(message);
        send(json);
        log.debug("发送消息: {}", json);
    }
    
    public void login(String username) {
        LoginRequest request = LoginRequest.builder()
                .username(username)
                .build();
        sendMessage(GameMessage.of(MessageType.LOGIN_REQUEST, request));
    }
    
    public void logout() {
        sendMessage(GameMessage.of(MessageType.LOGOUT));
    }
    
    public void enterRoom(int roomId, boolean isLeft) {
        RoomActionRequest request = RoomActionRequest.builder()
                .roomId(roomId)
                .isLeft(isLeft)
                .build();
        sendMessage(GameMessage.of(MessageType.ROOM_ENTER, request));
    }
    
    public void exitRoom() {
        sendMessage(GameMessage.of(MessageType.ROOM_EXIT));
    }
    
    public void enterWatch(int roomId) {
        RoomActionRequest request = RoomActionRequest.builder()
                .roomId(roomId)
                .isLeft(false)
                .build();
        sendMessage(GameMessage.of(MessageType.ROOM_WATCH_ENTER, request));
    }
    
    public void exitWatch() {
        sendMessage(GameMessage.of(MessageType.ROOM_WATCH_EXIT));
    }
    
    public void setReady(int roomId, boolean isLeft, boolean ready) {
        GameReadyDto dto = GameReadyDto.builder()
                .roomId(roomId)
                .isLeft(isLeft)
                .ready(ready)
                .build();
        sendMessage(GameMessage.of(MessageType.GAME_READY, dto));
    }
    
    public void sendMove(int roomId, boolean isLeft, int x, int y, int[][] chess) {
        GameMoveDto dto = GameMoveDto.builder()
                .roomId(roomId)
                .isLeft(isLeft)
                .x(x)
                .y(y)
                .chess(chess)
                .backChess(false)
                .build();
        sendMessage(GameMessage.of(MessageType.GAME_MOVE, dto));
    }
    
    public void sendGameOver(int roomId, boolean isLeftWinner) {
        GameOverDto dto = GameOverDto.builder()
                .roomId(roomId)
                .isLeftWinner(isLeftWinner)
                .build();
        sendMessage(GameMessage.of(MessageType.GAME_OVER, dto));
    }
    
    public void sendRegretRequest(int roomId, boolean isLeft) {
        RegretRequest dto = RegretRequest.builder()
                .roomId(roomId)
                .isLeft(isLeft)
                .build();
        sendMessage(GameMessage.of(MessageType.GAME_REGRET_REQUEST, dto));
    }
    
    public void sendRegretResponse(int roomId, boolean isLeft, boolean agreed) {
        RegretResponse dto = RegretResponse.builder()
                .roomId(roomId)
                .isLeft(isLeft)
                .agreed(agreed)
                .build();
        sendMessage(GameMessage.of(MessageType.GAME_REGRET_RESPONSE, dto));
    }
    
    public void sendSurrender() {
        sendMessage(GameMessage.of(MessageType.GAME_SURRENDER));
    }
    
    public void sendRoomChat(int roomId, String sender, String content) {
        ChatMessageDto dto = ChatMessageDto.builder()
                .roomId(roomId)
                .sender(sender)
                .content(content)
                .isPublic(false)
                .build();
        sendMessage(GameMessage.of(MessageType.CHAT_ROOM, dto));
    }
    
    public void sendPublicChat(String sender, String content) {
        ChatMessageDto dto = ChatMessageDto.builder()
                .sender(sender)
                .content(content)
                .isPublic(true)
                .build();
        sendMessage(GameMessage.of(MessageType.CHAT_PUBLIC, dto));
    }
}
