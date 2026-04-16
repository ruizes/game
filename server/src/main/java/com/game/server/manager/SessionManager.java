package com.game.server.manager;

import com.game.common.entity.User;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SessionManager {
    
    @Getter
    private final Map<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();
    
    @Getter
    private final Map<String, User> sessionUserMap = new ConcurrentHashMap<>();
    
    @Getter
    private final Map<String, WebSocketSession> userSessionMap = new ConcurrentHashMap<>();
    
    public void addSession(WebSocketSession session, User user) {
        String sessionId = session.getId();
        sessionMap.put(sessionId, session);
        sessionUserMap.put(sessionId, user);
        if (user != null) {
            userSessionMap.put(user.getName(), session);
        }
        log.info("添加会话 - sessionId: {}, user: {}", sessionId, user != null ? user.getName() : "null");
    }
    
    public void removeSession(WebSocketSession session) {
        String sessionId = session.getId();
        User user = sessionUserMap.remove(sessionId);
        sessionMap.remove(sessionId);
        if (user != null) {
            userSessionMap.remove(user.getName());
        }
        log.info("移除会话 - sessionId: {}, user: {}", sessionId, user != null ? user.getName() : "null");
    }
    
    public User getUserBySession(WebSocketSession session) {
        return sessionUserMap.get(session.getId());
    }
    
    public WebSocketSession getSessionByUser(User user) {
        if (user == null) return null;
        return userSessionMap.get(user.getName());
    }
    
    public WebSocketSession getSessionByUsername(String username) {
        return userSessionMap.get(username);
    }
    
    public List<User> getOnlineUsers() {
        return new ArrayList<>(sessionUserMap.values());
    }
    
    public int getOnlineCount() {
        return sessionMap.size();
    }
    
    public boolean isUserOnline(String username) {
        return userSessionMap.containsKey(username);
    }
}
