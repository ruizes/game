package com.game.common.constant;

public enum MessageType {
    
    LOGIN_REQUEST,
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    
    USER_LIST,
    
    ROOM_LIST,
    ROOM_ENTER,
    ROOM_EXIT,
    ROOM_PLAYER_UPDATE,
    ROOM_WATCH_ENTER,
    ROOM_WATCH_EXIT,
    ROOM_WATCHER_LIST,
    
    GAME_READY,
    GAME_START,
    GAME_MOVE,
    GAME_OVER,
    GAME_REGRET_REQUEST,
    GAME_REGRET_RESPONSE,
    GAME_SURRENDER,
    
    CHAT_PUBLIC,
    CHAT_ROOM,
    
    SERVER_ERROR,
    PONG
}
