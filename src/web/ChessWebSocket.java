package web;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.RoomPojo;
import entity.User;
import net.MyServer;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketMessage;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@WebSocket
public class ChessWebSocket {
    private static final Map<Session, WebClient> clients = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private Session session;
    private User user;
    private int currentRoomId = -1;
    private boolean isLeft = false;

    @OnWebSocketConnect
    public void onConnect(Session session) {
        this.session = session;
        WebClient client = new WebClient(session, this);
        clients.put(session, client);
        System.out.println("WebSocket连接建立: " + session.getRemoteAddress());
    }

    @OnWebSocketClose
    public void onClose(Session session, int statusCode, String reason) {
        WebClient client = clients.remove(session);
        if (client != null && user != null) {
            if (currentRoomId >= 0) {
                RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
                if (isLeft) {
                    room.setLeftPlayer(null);
                    room.setLeftReady(false);
                } else {
                    room.setRightPlayer(null);
                    room.setRightReady(false);
                }
                if (room.getLeftPlayer() == null && room.getRightPlayer() == null) {
                    room.setStatus(RoomPojo.IDLE);
                } else {
                    room.setStatus(RoomPojo.WAIT);
                }
                broadcastToAll(createMessage("roomList", MyServer.getMyServer().getRooms()));
            }
        }
        System.out.println("WebSocket连接关闭: " + session.getRemoteAddress());
    }

    @OnWebSocketMessage
    public void onMessage(Session session, String message) {
        try {
            Map<String, Object> msgMap = objectMapper.readValue(message, Map.class);
            String type = (String) msgMap.get("type");
            System.out.println("收到消息: " + type);
            
            switch (type) {
                case "login":
                    handleLogin(msgMap);
                    break;
                case "getRoomList":
                    handleGetRoomList();
                    break;
                case "enterRoom":
                    handleEnterRoom(msgMap);
                    break;
                case "ready":
                    handleReady();
                    break;
                case "move":
                    handleMove(msgMap);
                    break;
                case "regret":
                    handleRegret();
                    break;
                case "regretResult":
                    handleRegretResult(msgMap);
                    break;
                case "surrender":
                    handleSurrender();
                    break;
                case "exitRoom":
                    handleExitRoom();
                    break;
                case "chat":
                    handleChat(msgMap);
                    break;
                case "quickEnter":
                    handleQuickEnter();
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError("消息处理错误: " + e.getMessage());
        }
    }

    private void handleLogin(Map<String, Object> msgMap) {
        String username = (String) msgMap.get("username");
        if (username == null || username.trim().isEmpty()) {
            sendError("用户名不能为空");
            return;
        }
        
        String trimmedUsername = username.trim();
        this.user = new User(trimmedUsername);
        
        User dbUser = null;
        try {
            dbUser = MyServer.getMyServer().findUser(trimmedUsername);
        } catch (Exception e) {
            System.out.println("数据库查询失败，使用内存用户管理: " + e.getMessage());
        }
        
        if (dbUser != null) {
            this.user = dbUser;
        } else {
            User memoryUser = UserManager.findUser(trimmedUsername);
            if (memoryUser != null) {
                this.user = memoryUser;
            } else {
                try {
                    MyServer.getMyServer().insertUser(this.user);
                } catch (Exception e) {
                    System.out.println("数据库插入失败，使用内存用户管理: " + e.getMessage());
                    UserManager.insertUser(this.user);
                }
            }
        }
        
        sendMessage(createMessage("loginSuccess", this.user));
        
        List<RoomPojo> rooms = MyServer.getMyServer().getRooms();
        sendMessage(createMessage("roomList", rooms));
    }

    private void handleGetRoomList() {
        List<RoomPojo> rooms = MyServer.getMyServer().getRooms();
        sendMessage(createMessage("roomList", rooms));
    }

    private void handleEnterRoom(Map<String, Object> msgMap) {
        if (user == null) {
            sendError("请先登录");
            return;
        }
        
        int roomId = ((Number) msgMap.get("roomId")).intValue();
        this.isLeft = (Boolean) msgMap.get("isLeft");
        this.currentRoomId = roomId;
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(roomId);
        
        if (room.getStatus() == RoomPojo.PLAYING) {
            sendError("房间已满");
            return;
        }
        
        if (room.getStatus() == RoomPojo.IDLE) {
            room.setStatus(RoomPojo.WAIT);
            if (isLeft) {
                room.setLeftPlayer(user);
            } else {
                room.setRightPlayer(user);
            }
        } else if (room.getStatus() == RoomPojo.WAIT) {
            if (isLeft) {
                if (room.getLeftPlayer() != null) {
                    sendError("该位置已有人");
                    return;
                }
                room.setStatus(RoomPojo.PLAYING);
                room.setLeftPlayer(user);
            } else {
                if (room.getRightPlayer() != null) {
                    sendError("该位置已有人");
                    return;
                }
                room.setStatus(RoomPojo.PLAYING);
                room.setRightPlayer(user);
            }
        }
        
        sendMessage(createMessage("enterRoomSuccess", Map.of(
            "roomId", roomId,
            "isLeft", isLeft,
            "room", room
        )));
        
        broadcastToAll(createMessage("roomList", MyServer.getMyServer().getRooms()));
    }

    private void handleReady() {
        if (currentRoomId < 0) {
            sendError("请先进入房间");
            return;
        }
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
        
        if (isLeft) {
            room.setLeftReady(!room.isLeftReady());
        } else {
            room.setRightReady(!room.isRightReady());
        }
        
        broadcastRoomUpdate(room);
        
        if (room.isLeftReady() && room.isRightReady()) {
            sendToRoom(room, 
                createMessage("gameStart", Map.of("isBlack", true)),
                createMessage("gameStart", Map.of("isBlack", false))
            );
        }
    }

    private void handleMove(Map<String, Object> msgMap) {
        if (currentRoomId < 0) {
            sendError("请先进入房间");
            return;
        }
        
        int x = ((Number) msgMap.get("x")).intValue();
        int y = ((Number) msgMap.get("y")).intValue();
        int color = ((Number) msgMap.get("color")).intValue();
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
        
        sendToOpponent(room, createMessage("opponentMove", Map.of(
            "x", x,
            "y", y,
            "color", color
        )));
    }

    private void handleRegret() {
        if (currentRoomId < 0) {
            sendError("请先进入房间");
            return;
        }
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
        sendToOpponent(room, createMessage("regretRequest", Map.of(
            "from", user.getName()
        )));
    }

    private void handleRegretResult(Map<String, Object> msgMap) {
        boolean agreed = (Boolean) msgMap.get("agreed");
        if (currentRoomId < 0) {
            return;
        }
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
        
        sendToOpponent(room, createMessage("regretResult", Map.of(
            "agreed", agreed
        )));
    }

    private void handleSurrender() {
        if (currentRoomId < 0) {
            sendError("请先进入房间");
            return;
        }
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
        
        sendToOpponent(room, createMessage("gameOver", Map.of(
            "winner", isLeft ? "right" : "left",
            "reason", "认输"
        )));
        
        try {
            if (isLeft) {
                MyServer.getMyServer().updateLoseNum(user);
                if (room.getRightPlayer() != null) {
                    MyServer.getMyServer().updateWinNum(room.getRightPlayer());
                }
            } else {
                MyServer.getMyServer().updateLoseNum(user);
                if (room.getLeftPlayer() != null) {
                    MyServer.getMyServer().updateWinNum(room.getLeftPlayer());
                }
            }
        } catch (Exception e) {
            System.out.println("数据库更新失败: " + e.getMessage());
            UserManager.updateLoseNum(user.getName());
            if (isLeft && room.getRightPlayer() != null) {
                UserManager.updateWinNum(room.getRightPlayer().getName());
            } else if (!isLeft && room.getLeftPlayer() != null) {
                UserManager.updateWinNum(room.getLeftPlayer().getName());
            }
        }
    }

    private void handleExitRoom() {
        if (currentRoomId < 0) {
            return;
        }
        
        RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
        
        if (isLeft) {
            room.setLeftPlayer(null);
            room.setLeftReady(false);
        } else {
            room.setRightPlayer(null);
            room.setRightReady(false);
        }
        
        if (room.getLeftPlayer() == null && room.getRightPlayer() == null) {
            room.setStatus(RoomPojo.IDLE);
        } else {
            room.setStatus(RoomPojo.WAIT);
        }
        
        sendToOpponent(room, createMessage("opponentExit", Map.of()));
        
        currentRoomId = -1;
        isLeft = false;
        
        broadcastToAll(createMessage("roomList", MyServer.getMyServer().getRooms()));
    }

    private void handleChat(Map<String, Object> msgMap) {
        String content = (String) msgMap.get("content");
        if (currentRoomId >= 0 && content != null && !content.trim().isEmpty()) {
            RoomPojo room = MyServer.getMyServer().getRooms().get(currentRoomId);
            sendToOpponent(room, createMessage("chat", Map.of(
                "from", user.getName(),
                "content", content
            )));
        }
    }

    private void handleQuickEnter() {
        if (user == null) {
            sendError("请先登录");
            return;
        }
        
        List<RoomPojo> rooms = MyServer.getMyServer().getRooms();
        
        for (int i = 0; i < rooms.size(); i++) {
            RoomPojo room = rooms.get(i);
            if (room.getStatus() == RoomPojo.WAIT) {
                if (room.getLeftPlayer() == null) {
                    this.isLeft = true;
                    this.currentRoomId = i;
                    room.setLeftPlayer(user);
                    room.setStatus(RoomPojo.PLAYING);
                } else if (room.getRightPlayer() == null) {
                    this.isLeft = false;
                    this.currentRoomId = i;
                    room.setRightPlayer(user);
                    room.setStatus(RoomPojo.PLAYING);
                }
                
                sendMessage(createMessage("enterRoomSuccess", Map.of(
                    "roomId", i,
                    "isLeft", isLeft,
                    "room", room
                )));
                
                broadcastToAll(createMessage("roomList", rooms));
                return;
            }
        }
        
        for (int i = 0; i < rooms.size(); i++) {
            RoomPojo room = rooms.get(i);
            if (room.getStatus() == RoomPojo.IDLE) {
                this.isLeft = true;
                this.currentRoomId = i;
                room.setLeftPlayer(user);
                room.setStatus(RoomPojo.WAIT);
                
                sendMessage(createMessage("enterRoomSuccess", Map.of(
                    "roomId", i,
                    "isLeft", isLeft,
                    "room", room
                )));
                
                broadcastToAll(createMessage("roomList", rooms));
                return;
            }
        }
        
        sendError("没有可用的房间");
    }

    private void broadcastRoomUpdate(RoomPojo room) {
        for (WebClient client : clients.values()) {
            ChessWebSocket ws = client.getWebSocket();
            if (ws.currentRoomId == room.getRid()) {
                ws.sendMessage(createMessage("roomUpdate", room));
            }
        }
    }

    private void sendToRoom(RoomPojo room, String leftMsg, String rightMsg) {
        for (WebClient client : clients.values()) {
            ChessWebSocket ws = client.getWebSocket();
            if (ws.currentRoomId == room.getRid()) {
                if (ws.isLeft) {
                    ws.sendMessage(leftMsg);
                } else {
                    ws.sendMessage(rightMsg);
                }
            }
        }
    }

    private void sendToOpponent(RoomPojo room, String message) {
        for (WebClient client : clients.values()) {
            ChessWebSocket ws = client.getWebSocket();
            if (ws.currentRoomId == room.getRid() && ws.isLeft != this.isLeft) {
                ws.sendMessage(message);
                return;
            }
        }
    }

    private void broadcastToAll(String message) {
        for (WebClient client : clients.values()) {
            try {
                client.getSession().getRemote().sendString(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String createMessage(String type, Object data) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                "type", type,
                "data", data
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"type\":\"error\",\"data\":\"消息创建失败\"}";
        }
    }

    public void sendMessage(String message) {
        try {
            if (session != null && session.isOpen()) {
                session.getRemote().sendString(message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendError(String message) {
        sendMessage(createMessage("error", message));
    }

    public static class WebClient {
        private Session session;
        private ChessWebSocket webSocket;

        public WebClient(Session session, ChessWebSocket webSocket) {
            this.session = session;
            this.webSocket = webSocket;
        }

        public Session getSession() {
            return session;
        }

        public ChessWebSocket getWebSocket() {
            return webSocket;
        }
    }
}
