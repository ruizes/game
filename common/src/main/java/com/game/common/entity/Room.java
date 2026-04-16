package com.game.common.entity;

import com.game.common.constant.RoomStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Room implements Serializable {
    
    private int id;
    private User leftPlayer;
    private User rightPlayer;
    private RoomStatus status;
    private boolean leftReady;
    private boolean rightReady;
    private boolean leftPlay;
    private boolean rightPlay;
    
    @Builder.Default
    private List<User> watchers = new ArrayList<>();
    
    public Room(int id) {
        this.id = id;
        this.status = RoomStatus.IDLE;
        this.leftReady = false;
        this.rightReady = false;
        this.leftPlay = false;
        this.rightPlay = false;
        this.watchers = new ArrayList<>();
    }
    
    public int getWatcherCount() {
        return watchers != null ? watchers.size() : 0;
    }
    
    public void addWatcher(User user) {
        if (watchers == null) {
            watchers = new ArrayList<>();
        }
        if (!watchers.contains(user)) {
            watchers.add(user);
        }
    }
    
    public void removeWatcher(User user) {
        if (watchers != null) {
            watchers.remove(user);
        }
    }
    
    public boolean isPlayer(User user) {
        if (user == null) return false;
        return (leftPlayer != null && leftPlayer.equals(user)) ||
               (rightPlayer != null && rightPlayer.equals(user));
    }
    
    public boolean isWatcher(User user) {
        if (user == null || watchers == null) return false;
        return watchers.contains(user);
    }
}
