package com.fivechess.service;

import com.fivechess.entity.User;
import com.fivechess.model.Message;
import com.fivechess.model.Room;
import com.fivechess.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class GameService {

    @Autowired
    private UserRepository userRepository;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Integer> userRooms = new ConcurrentHashMap<>();
    private final Map<Integer, Room> rooms = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GameService() {
        for (int i = 0; i < 12; i++) {
            rooms.put(i, new Room(i));
        }
    }

    public void addSession(String username, WebSocketSession session) {
        sessions.put(username, session);
        log.info("用户 {} 已连接", username);
    }

    public void removeSession(String username) {
        sessions.remove(username);
        Integer roomId = userRooms.get(username);
        if (roomId != null) {
            leaveRoom(username, roomId);
        }
        log.info("用户 {} 已断开连接", username);
    }

    public User loginOrRegister(String username) {
        Optional<User> userOpt = userRepository.findById(username);
        if (userOpt.isPresent()) {
            return userOpt.get();
        }
        User newUser = new User();
        newUser.setName(username);
        newUser.setFileName("1.jpg");
        newUser.setWinNum(0);
        newUser.setLoseNum(0);
        newUser.setTiedNum(0);
        return userRepository.save(newUser);
    }

    public List<Room> getRoomList() {
        return new ArrayList<>(rooms.values());
    }

    public List<String> getOnlineUsers() {
        return new ArrayList<>(sessions.keySet());
    }

    public Room joinRoom(String username, Integer roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return null;
        }

        Integer oldRoomId = userRooms.get(username);
        if (oldRoomId != null && !oldRoomId.equals(roomId)) {
            leaveRoom(username, oldRoomId);
        }

        if (room.isFull()) {
            return null;
        }

        room.addPlayer(username);
        userRooms.put(username, roomId);

        broadcastToRoom(roomId, new Message("ROOM_UPDATE", null, room));

        if (room.isFull()) {
            broadcastToRoom(roomId, new Message("GAME_START", null, room));
        }

        return room;
    }

    public void leaveRoom(String username, Integer roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return;
        }

        room.removePlayer(username);
        userRooms.remove(username);

        broadcastToRoom(roomId, new Message("ROOM_UPDATE", null, room));
        broadcastToRoom(roomId, new Message("GAME_END", username, "对手离开"));
    }

    public boolean makeMove(String username, Integer roomId, Integer x, Integer y) {
        Room room = rooms.get(roomId);
        if (room == null || !room.isGameStarted()) {
            return false;
        }

        Integer playerNum = room.getPlayerNumber(username);
        if (playerNum == null || playerNum != room.getCurrentPlayer()) {
            return false;
        }

        if (room.getBoard()[x][y] != null) {
            return false;
        }

        String color = playerNum == 1 ? "BLACK" : "WHITE";
        room.getBoard()[x][y] = color;

        boolean win = checkWin(room.getBoard(), x, y, color);

        broadcastToRoom(roomId, new Message("MOVE", username, Map.of(
                "x", x,
                "y", y,
                "color", color,
                "room", room
        )));

        if (win) {
            broadcastToRoom(roomId, new Message("GAME_END", username, "win"));
            updateGameStats(username, room.getOtherPlayer(username));
            room.reset();
        } else {
            room.setCurrentPlayer(room.getCurrentPlayer() == 1 ? 2 : 1);
        }

        return true;
    }

    private boolean checkWin(String[][] board, int x, int y, String color) {
        int[][] directions = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

        for (int[] dir : directions) {
            int count = 1;
            for (int i = 1; i < 5; i++) {
                int nx = x + dir[0] * i;
                int ny = y + dir[1] * i;
                if (nx >= 0 && nx < 15 && ny >= 0 && ny < 15 && color.equals(board[nx][ny])) {
                    count++;
                } else {
                    break;
                }
            }
            for (int i = 1; i < 5; i++) {
                int nx = x - dir[0] * i;
                int ny = y - dir[1] * i;
                if (nx >= 0 && nx < 15 && ny >= 0 && ny < 15 && color.equals(board[nx][ny])) {
                    count++;
                } else {
                    break;
                }
            }
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    private void updateGameStats(String winner, String loser) {
        if (winner != null) {
            User winnerUser = userRepository.findById(winner).orElse(null);
            if (winnerUser != null) {
                winnerUser.setWinNum(winnerUser.getWinNum() + 1);
                userRepository.save(winnerUser);
            }
        }
        if (loser != null) {
            User loserUser = userRepository.findById(loser).orElse(null);
            if (loserUser != null) {
                loserUser.setLoseNum(loserUser.getLoseNum() + 1);
                userRepository.save(loserUser);
            }
        }
    }

    public void sendMessage(String username, String content) {
        broadcastToAll(new Message("CHAT", username, content));
    }

    private void broadcastToRoom(Integer roomId, Message message) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return;
        }
        List<String> players = Arrays.asList(room.getPlayer1(), room.getPlayer2());
        for (String player : players) {
            if (player != null) {
                sendToUser(player, message);
            }
        }
    }

    private void broadcastToAll(Message message) {
        for (String username : sessions.keySet()) {
            sendToUser(username, message);
        }
    }

    public void sendToUser(String username, Message message) {
        WebSocketSession session = sessions.get(username);
        if (session != null && session.isOpen()) {
            try {
                String json = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(json));
            } catch (IOException e) {
                log.error("发送消息失败: {}", e.getMessage());
            }
        }
    }
}
