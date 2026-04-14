package web;

import entity.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserManager {
    private static final Map<String, User> users = new ConcurrentHashMap<>();
    
    public static User findUser(String username) {
        return users.get(username);
    }
    
    public static void insertUser(User user) {
        if (!users.containsKey(user.getName())) {
            users.put(user.getName(), user);
        }
    }
    
    public static void updateUserImag(String filename, String username) {
        User user = users.get(username);
        if (user != null) {
            user.setFileName(filename);
        }
    }
    
    public static void updateWinNum(String username) {
        User user = users.get(username);
        if (user != null) {
            user.setWinNum(user.getWinNum() + 1);
        }
    }
    
    public static void updateLoseNum(String username) {
        User user = users.get(username);
        if (user != null) {
            user.setLoseNum(user.getLoseNum() + 1);
        }
    }
}
