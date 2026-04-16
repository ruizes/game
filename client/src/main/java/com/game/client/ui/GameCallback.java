package com.game.client.ui;

import com.game.common.dto.*;
import com.game.common.entity.User;

import java.util.List;

public interface GameCallback {
    
    void onLoginSuccess(User user);
    
    void onLoginFailed(String message);
    
    void onDisconnect();
    
    void onUserListUpdate(List<UserDto> users);
    
    void onRoomListUpdate(List<RoomDto> rooms);
    
    void onRoomUpdate(RoomDto room);
    
    void onWatchEnter(RoomDto room);
    
    void onWatcherListUpdate(WatcherListDto watchers);
    
    void onGameReady(GameReadyDto ready);
    
    void onGameStart();
    
    void onGameMove(GameMoveDto move);
    
    void onGameOver(GameOverDto over);
    
    void onRegretRequest(RegretRequest request);
    
    void onRegretResponse(RegretResponse response);
    
    void onRoomChat(ChatMessageDto chat);
    
    void onPublicChat(ChatMessageDto chat);
}
