package com.game.common.constant;

public enum RoomStatus {
    
    IDLE(0),
    WAIT(1),
    PLAYING(2);
    
    private final int value;
    
    RoomStatus(int value) {
        this.value = value;
    }
    
    public int getValue() {
        return value;
    }
    
    public static RoomStatus fromValue(int value) {
        for (RoomStatus status : values()) {
            if (status.value == value) {
                return status;
            }
        }
        return IDLE;
    }
}
