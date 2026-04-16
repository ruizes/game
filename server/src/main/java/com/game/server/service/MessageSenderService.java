package com.game.server.service;

import com.game.common.constant.MessageType;
import com.game.common.dto.*;
import com.game.common.entity.Room;
import com.game.common.entity.User;
import com.game.common.util.JsonUtil;
import com.game.server.manager.RoomManager;
import com.game.server.manager.SessionManager;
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
public class MessageSenderService {
    
    private final SessionManager sessionManager;
    private final RoomManager roomManager;
    
    public void sendToSession(WebSocketSession session, GameMessage<?> message) {
        if (session == null || !session.isOpen()) {
            return;
        }
        
        try {
            String json = JsonUtil.toJson(message);
            session.sendMessage(new TextMessage(json));
            log.debug("发送消息到会话 {}: {}", session.getId(), message.getType());
        } catch (IOException e) {
            log.error("发送消息失败: {}", e.getMessage(), e);
        }
    }
    
    public void sendToUser(User user, GameMessage<?> message) {
        WebSocketSession session = sessionManager.getSessionByUser(user);
        sendToSession(session, message);
    }
    
    public void sendToUsername(String username, GameMessage<?> message) {
        WebSocketSession session = sessionManager.getSessionByUsername(username);
        sendToSession(session, message);
    }
    
    public void broadcast(GameMessage<?> message) {
        String json = JsonUtil.toJson(message);
        TextMessage textMessage = new TextMessage(json);
        
        for (WebSocketSession session : sessionManager.getSessionMap().values()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    log.error("广播消息失败: {}", e.getMessage(), e);
                }
            }
        }
        log.debug("广播消息: {}", message.getType());
    }
    
    public void broadcastUserList() {
        List<UserDto> users = sessionManager.getOnlineUsers().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        UserListDto userListDto = UserListDto.builder()
                .users(users)
                .build();
        
        broadcast(GameMessage.of(MessageType.USER_LIST, userListDto));
        log.debug("广播在线用户列表，共 {} 人在线", users.size());
    }
    
    public void broadcastRoomList() {
        List<RoomDto> rooms = roomManager.getAllRooms().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        RoomListDto roomListDto = RoomListDto.builder()
                .rooms(rooms)
                .build();
        
        broadcast(GameMessage.of(MessageType.ROOM_LIST, roomListDto));
    }
    
    public void broadcastRoomUpdate(int roomId) {
        Room room = roomManager.getRoom(roomId);
        if (room == null) {
            return;
        }
        
        RoomDto roomDto = convertToDto(room);
        
        GameMessage<RoomDto> message = GameMessage.of(MessageType.ROOM_PLAYER_UPDATE, roomDto);
        
        sendToRoomPlayers(roomId, message);
        sendToRoomWatchers(roomId, message);
        
        broadcastRoomList();
        log.debug("广播房间 {} 更新", roomId);
    }
    
    public void sendToRoomPlayers(int roomId, GameMessage<?> message) {
        Room room = roomManager.getRoom(roomId);
        if (room == null) {
            return;
        }
        
        if (room.getLeftPlayer() != null) {
            sendToUser(room.getLeftPlayer(), message);
        }
        if (room.getRightPlayer() != null) {
            sendToUser(room.getRightPlayer(), message);
        }
    }
    
    public void sendToRoomWatchers(int roomId, GameMessage<?> message) {
        Room room = roomManager.getRoom(roomId);
        if (room == null || room.getWatchers() == null) {
            return;
        }
        
        for (User watcher : room.getWatchers()) {
            sendToUser(watcher, message);
        }
    }
    
    public void sendRoomChat(int roomId, String sender, String content) {
        ChatMessageDto chatDto = ChatMessageDto.builder()
                .roomId(roomId)
                .sender(sender)
                .content(content)
                .isPublic(false)
                .build();
        
        GameMessage<ChatMessageDto> message = GameMessage.of(MessageType.CHAT_ROOM, chatDto);
        
        sendToRoomPlayers(roomId, message);
        sendToRoomWatchers(roomId, message);
        
        log.debug("房间 {} 聊天: {} - {}", roomId, sender, content);
    }
    
    public void broadcastPublicChat(String sender, String content) {
        ChatMessageDto chatDto = ChatMessageDto.builder()
                .sender(sender)
                .content(content)
                .isPublic(true)
                .build();
        
        broadcast(GameMessage.of(MessageType.CHAT_PUBLIC, chatDto));
        log.debug("公共聊天: {} - {}", sender, content);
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
