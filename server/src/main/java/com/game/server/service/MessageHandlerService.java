package com.game.server.service;

import com.game.common.constant.MessageType;
import com.game.common.dto.*;
import com.game.common.entity.Room;
import com.game.common.entity.User;
import com.game.common.util.JsonUtil;
import com.game.server.manager.RoomManager;
import com.game.server.manager.SessionManager;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageHandlerService {
    
    private final SessionManager sessionManager;
    private final RoomManager roomManager;
    private final UserService userService;
    private final MessageSenderService messageSenderService;
    
    public void handleMessage(WebSocketSession session, GameMessage<?> message, String rawJson) {
        MessageType type = message.getType();
        if (type == null) {
            log.warn("未知消息类型");
            return;
        }
        
        log.info("处理消息类型: {}", type);
        
        switch (type) {
            case LOGIN_REQUEST -> handleLogin(session, rawJson);
            case LOGOUT -> handleLogout(session);
            case ROOM_ENTER -> handleRoomEnter(session, rawJson);
            case ROOM_EXIT -> handleRoomExit(session);
            case ROOM_WATCH_ENTER -> handleWatchEnter(session, rawJson);
            case ROOM_WATCH_EXIT -> handleWatchExit(session);
            case GAME_READY -> handleGameReady(session, rawJson);
            case GAME_MOVE -> handleGameMove(session, rawJson);
            case GAME_OVER -> handleGameOver(session, rawJson);
            case GAME_REGRET_REQUEST -> handleRegretRequest(session, rawJson);
            case GAME_REGRET_RESPONSE -> handleRegretResponse(session, rawJson);
            case GAME_SURRENDER -> handleSurrender(session);
            case CHAT_ROOM -> handleRoomChat(session, rawJson);
            case CHAT_PUBLIC -> handlePublicChat(session, rawJson);
            case PONG -> log.debug("收到心跳响应");
            default -> log.warn("未处理的消息类型: {}", type);
        }
    }
    
    public void handleDisconnect(WebSocketSession session) {
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        log.info("用户断开连接: {}", user.getName());
        
        Room playerRoom = roomManager.findUserRoom(user);
        if (playerRoom != null) {
            roomManager.exitRoom(playerRoom.getId(), user);
            messageSenderService.broadcastRoomUpdate(playerRoom.getId());
        }
        
        Room watcherRoom = roomManager.findWatcherRoom(user);
        if (watcherRoom != null) {
            roomManager.exitWatch(watcherRoom.getId(), user);
            messageSenderService.broadcastRoomUpdate(watcherRoom.getId());
        }
        
        messageSenderService.broadcastUserList();
    }
    
    private void handleLogin(WebSocketSession session, String rawJson) {
        GameMessage<LoginRequest> message = JsonUtil.fromJson(rawJson, 
                new TypeReference<GameMessage<LoginRequest>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        String username = message.getPayload().getUsername();
        log.info("用户登录请求: {}", username);
        
        if (sessionManager.isUserOnline(username)) {
            messageSenderService.sendToSession(session, GameMessage.of(
                    MessageType.LOGIN_FAILED, 
                    LoginResponse.builder().success(false).message("该用户已在线").build()
            ));
            return;
        }
        
        User user = userService.findOrCreateUser(username);
        sessionManager.addSession(session, user);
        
        messageSenderService.sendToSession(session, GameMessage.of(
                MessageType.LOGIN_SUCCESS,
                LoginResponse.builder()
                        .success(true)
                        .message("登录成功")
                        .user(convertToDto(user))
                        .build()
        ));
        
        messageSenderService.sendToSession(session, GameMessage.of(
                MessageType.ROOM_LIST,
                RoomListDto.builder()
                        .rooms(roomManager.getAllRooms().stream()
                                .map(this::convertToDto)
                                .collect(Collectors.toList()))
                        .build()
        ));
        
        messageSenderService.broadcastUserList();
    }
    
    private void handleLogout(WebSocketSession session) {
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        log.info("用户登出: {}", user.getName());
        handleDisconnect(session);
    }
    
    private void handleRoomEnter(WebSocketSession session, String rawJson) {
        GameMessage<RoomActionRequest> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<RoomActionRequest>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        int roomId = message.getPayload().getRoomId();
        boolean isLeft = message.getPayload().isLeft();
        
        log.info("用户 {} 进入房间 {}，座位: {}", user.getName(), roomId, isLeft ? "左" : "右");
        
        Room room = roomManager.enterRoom(roomId, user, isLeft);
        if (room == null) {
            log.warn("进入房间失败: roomId={}", roomId);
            return;
        }
        
        messageSenderService.broadcastRoomUpdate(roomId);
    }
    
    private void handleRoomExit(WebSocketSession session) {
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        Room room = roomManager.findUserRoom(user);
        if (room == null) {
            return;
        }
        
        log.info("用户 {} 退出房间 {}", user.getName(), room.getId());
        roomManager.exitRoom(room.getId(), user);
        messageSenderService.broadcastRoomUpdate(room.getId());
    }
    
    private void handleWatchEnter(WebSocketSession session, String rawJson) {
        GameMessage<RoomActionRequest> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<RoomActionRequest>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        int roomId = message.getPayload().getRoomId();
        log.info("用户 {} 进入房间 {} 观战", user.getName(), roomId);
        
        boolean success = roomManager.enterWatch(roomId, user);
        if (success) {
            Room room = roomManager.getRoom(roomId);
            
            messageSenderService.sendToSession(session, GameMessage.of(
                    MessageType.ROOM_WATCH_ENTER,
                    convertToDto(room)
            ));
            
            messageSenderService.broadcastRoomUpdate(roomId);
            
            messageSenderService.sendRoomChat(roomId, "系统", user.getName() + " 进入房间观战");
        }
    }
    
    private void handleWatchExit(WebSocketSession session) {
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        Room room = roomManager.findWatcherRoom(user);
        if (room == null) {
            return;
        }
        
        log.info("用户 {} 退出房间 {} 观战", user.getName(), room.getId());
        roomManager.exitWatch(room.getId(), user);
        messageSenderService.broadcastRoomUpdate(room.getId());
        messageSenderService.sendRoomChat(room.getId(), "系统", user.getName() + " 退出观战");
    }
    
    private void handleGameReady(WebSocketSession session, String rawJson) {
        GameMessage<GameReadyDto> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<GameReadyDto>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        int roomId = message.getPayload().getRoomId();
        boolean isLeft = message.getPayload().isLeft();
        boolean ready = message.getPayload().isReady();
        
        log.info("用户 {} 房间 {} 准备状态: {}", user.getName(), roomId, ready);
        
        roomManager.setReady(roomId, isLeft, ready);
        
        Room room = roomManager.getRoom(roomId);
        GameMessage<RoomDto> roomUpdateMsg = GameMessage.of(MessageType.ROOM_PLAYER_UPDATE, convertToDto(room));
        
        messageSenderService.sendToRoomPlayers(roomId, roomUpdateMsg);
        messageSenderService.sendToRoomWatchers(roomId, roomUpdateMsg);
        
        if (room.isLeftReady() && room.isRightReady()) {
            log.info("房间 {} 游戏开始", roomId);
            GameMessage<Void> startMsg = GameMessage.of(MessageType.GAME_START);
            messageSenderService.sendToRoomPlayers(roomId, startMsg);
            messageSenderService.sendToRoomWatchers(roomId, startMsg);
        }
    }
    
    private void handleGameMove(WebSocketSession session, String rawJson) {
        GameMessage<GameMoveDto> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<GameMoveDto>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        GameMoveDto moveDto = message.getPayload();
        int roomId = moveDto.getRoomId();
        
        log.debug("房间 {} 落子: x={}, y={}", roomId, moveDto.getX(), moveDto.getY());
        
        GameMessage<GameMoveDto> forwardMsg = GameMessage.of(MessageType.GAME_MOVE, moveDto);
        
        messageSenderService.sendToRoomPlayers(roomId, forwardMsg);
        messageSenderService.sendToRoomWatchers(roomId, forwardMsg);
    }
    
    private void handleGameOver(WebSocketSession session, String rawJson) {
        GameMessage<GameOverDto> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<GameOverDto>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        GameOverDto overDto = message.getPayload();
        int roomId = overDto.getRoomId();
        
        Room room = roomManager.getRoom(roomId);
        if (room != null) {
            if (overDto.isLeftWinner()) {
                if (room.getLeftPlayer() != null) {
                    userService.incrementWin(room.getLeftPlayer().getName());
                }
                if (room.getRightPlayer() != null) {
                    userService.incrementLose(room.getRightPlayer().getName());
                }
            } else {
                if (room.getRightPlayer() != null) {
                    userService.incrementWin(room.getRightPlayer().getName());
                }
                if (room.getLeftPlayer() != null) {
                    userService.incrementLose(room.getLeftPlayer().getName());
                }
            }
            
            room.setLeftReady(false);
            room.setRightReady(false);
        }
        
        log.info("房间 {} 游戏结束，左边获胜: {}", roomId, overDto.isLeftWinner());
        
        GameMessage<GameOverDto> overMsg = GameMessage.of(MessageType.GAME_OVER, overDto);
        messageSenderService.sendToRoomPlayers(roomId, overMsg);
        messageSenderService.sendToRoomWatchers(roomId, overMsg);
    }
    
    private void handleRegretRequest(WebSocketSession session, String rawJson) {
        GameMessage<RegretRequest> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<RegretRequest>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        RegretRequest request = message.getPayload();
        log.info("用户 {} 请求悔棋，房间 {}", user.getName(), request.getRoomId());
        
        GameMessage<RegretRequest> forwardMsg = GameMessage.of(MessageType.GAME_REGRET_REQUEST, request);
        
        Room room = roomManager.getRoom(request.getRoomId());
        if (room != null) {
            if (request.isLeft()) {
                if (room.getRightPlayer() != null) {
                    messageSenderService.sendToUser(room.getRightPlayer(), forwardMsg);
                }
            } else {
                if (room.getLeftPlayer() != null) {
                    messageSenderService.sendToUser(room.getLeftPlayer(), forwardMsg);
                }
            }
        }
    }
    
    private void handleRegretResponse(WebSocketSession session, String rawJson) {
        GameMessage<RegretResponse> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<RegretResponse>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        RegretResponse response = message.getPayload();
        log.info("悔棋响应: 房间 {}, 同意: {}", response.getRoomId(), response.isAgreed());
        
        GameMessage<RegretResponse> forwardMsg = GameMessage.of(MessageType.GAME_REGRET_RESPONSE, response);
        
        Room room = roomManager.getRoom(response.getRoomId());
        if (room != null) {
            if (response.isLeft()) {
                if (room.getLeftPlayer() != null) {
                    messageSenderService.sendToUser(room.getLeftPlayer(), forwardMsg);
                }
            } else {
                if (room.getRightPlayer() != null) {
                    messageSenderService.sendToUser(room.getRightPlayer(), forwardMsg);
                }
            }
        }
    }
    
    private void handleSurrender(WebSocketSession session) {
        User user = sessionManager.getUserBySession(session);
        if (user == null) {
            return;
        }
        
        Room room = roomManager.findUserRoom(user);
        if (room == null) {
            return;
        }
        
        boolean isLeft = user.equals(room.getLeftPlayer());
        log.info("用户 {} 认输，房间 {}", user.getName(), room.getId());
        
        GameOverDto overDto = GameOverDto.builder()
                .roomId(room.getId())
                .isLeftWinner(!isLeft)
                .build();
        
        handleGameOver(session, JsonUtil.toJson(GameMessage.of(MessageType.GAME_OVER, overDto)));
    }
    
    private void handleRoomChat(WebSocketSession session, String rawJson) {
        GameMessage<ChatMessageDto> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<ChatMessageDto>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        ChatMessageDto chatDto = message.getPayload();
        log.debug("房间聊天: roomId={}, sender={}, content={}", 
                chatDto.getRoomId(), chatDto.getSender(), chatDto.getContent());
        
        messageSenderService.sendRoomChat(chatDto.getRoomId(), chatDto.getSender(), chatDto.getContent());
    }
    
    private void handlePublicChat(WebSocketSession session, String rawJson) {
        GameMessage<ChatMessageDto> message = JsonUtil.fromJson(rawJson,
                new TypeReference<GameMessage<ChatMessageDto>>() {});
        if (message == null || message.getPayload() == null) {
            return;
        }
        
        ChatMessageDto chatDto = message.getPayload();
        log.debug("公共聊天: sender={}, content={}", chatDto.getSender(), chatDto.getContent());
        
        messageSenderService.broadcastPublicChat(chatDto.getSender(), chatDto.getContent());
    }
    
    private UserDto convertToDto(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .name(user.getName())
                .fileName(user.getFileName())
                .winNum(user.getWinNum())
                .loseNum(user.getLoseNum())
                .tiedNum(user.getTiedNum())
                .build();
    }
    
    private RoomDto convertToDto(Room room) {
        if (room == null) return null;
        return RoomDto.builder()
                .id(room.getId())
                .leftPlayer(convertToDto(room.getLeftPlayer()))
                .rightPlayer(convertToDto(room.getRightPlayer()))
                .status(room.getStatus())
                .leftReady(room.isLeftReady())
                .rightReady(room.isRightReady())
                .watchers(room.getWatchers().stream()
                        .map(this::convertToDto)
                        .collect(Collectors.toList()))
                .watcherCount(room.getWatcherCount())
                .build();
    }
}
