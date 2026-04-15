package com.game.server.manager;

import com.game.common.constant.RoomStatus;
import com.game.common.entity.Room;
import com.game.common.entity.User;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RoomManager {
    
    @Getter
    private final Map<Integer, Room> rooms = new ConcurrentHashMap<>();
    
    private static final int MAX_ROOMS = 12;
    
    @PostConstruct
    public void init() {
        for (int i = 0; i < MAX_ROOMS; i++) {
            rooms.put(i, new Room(i));
        }
        log.info("房间管理器初始化完成，共 {} 个房间", MAX_ROOMS);
    }
    
    public Room getRoom(int roomId) {
        return rooms.get(roomId);
    }
    
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }
    
    public Room enterRoom(int roomId, User user, boolean isLeft) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return null;
        }
        
        synchronized (room) {
            if (isLeft) {
                if (room.getLeftPlayer() != null) {
                    return null;
                }
                room.setLeftPlayer(user);
            } else {
                if (room.getRightPlayer() != null) {
                    return null;
                }
                room.setRightPlayer(user);
            }
            
            updateRoomStatus(room);
            log.info("用户 {} 进入房间 {}，座位: {}", user.getName(), roomId, isLeft ? "左" : "右");
        }
        
        return room;
    }
    
    public Room exitRoom(int roomId, User user) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return null;
        }
        
        synchronized (room) {
            if (user.equals(room.getLeftPlayer())) {
                room.setLeftPlayer(null);
                room.setLeftReady(false);
                room.setLeftPlay(false);
                log.info("用户 {} 离开房间 {} 左座位", user.getName(), roomId);
            } else if (user.equals(room.getRightPlayer())) {
                room.setRightPlayer(null);
                room.setRightReady(false);
                room.setRightPlay(false);
                log.info("用户 {} 离开房间 {} 右座位", user.getName(), roomId);
            }
            
            updateRoomStatus(room);
        }
        
        return room;
    }
    
    public boolean enterWatch(int roomId, User user) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return false;
        }
        
        if (room.isPlayer(user)) {
            log.warn("用户 {} 是房间 {} 的玩家，不能进入观战", user.getName(), roomId);
            return false;
        }
        
        synchronized (room) {
            room.addWatcher(user);
            log.info("用户 {} 进入房间 {} 观战", user.getName(), roomId);
        }
        
        return true;
    }
    
    public boolean exitWatch(int roomId, User user) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return false;
        }
        
        synchronized (room) {
            room.removeWatcher(user);
            log.info("用户 {} 退出房间 {} 观战", user.getName(), roomId);
        }
        
        return true;
    }
    
    public Room findUserRoom(User user) {
        for (Room room : rooms.values()) {
            if (room.isPlayer(user)) {
                return room;
            }
        }
        return null;
    }
    
    public Room findWatcherRoom(User user) {
        for (Room room : rooms.values()) {
            if (room.isWatcher(user)) {
                return room;
            }
        }
        return null;
    }
    
    private void updateRoomStatus(Room room) {
        if (room.getLeftPlayer() == null && room.getRightPlayer() == null) {
            room.setStatus(RoomStatus.IDLE);
        } else if (room.getLeftPlayer() == null || room.getRightPlayer() == null) {
            room.setStatus(RoomStatus.WAIT);
        } else {
            if (room.isLeftReady() && room.isRightReady()) {
                room.setStatus(RoomStatus.PLAYING);
            } else {
                room.setStatus(RoomStatus.WAIT);
            }
        }
    }
    
    public void setReady(int roomId, boolean isLeft, boolean ready) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return;
        }
        
        synchronized (room) {
            if (isLeft) {
                room.setLeftReady(ready);
            } else {
                room.setRightReady(ready);
            }
            
            if (room.isLeftReady() && room.isRightReady()) {
                room.setStatus(RoomStatus.PLAYING);
                log.info("房间 {} 游戏开始", roomId);
            } else {
                room.setStatus(RoomStatus.WAIT);
            }
        }
    }
}
