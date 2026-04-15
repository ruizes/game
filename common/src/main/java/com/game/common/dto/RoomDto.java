package com.game.common.dto;

import com.game.common.constant.RoomStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto implements Serializable {
    private int id;
    private UserDto leftPlayer;
    private UserDto rightPlayer;
    private RoomStatus status;
    private boolean leftReady;
    private boolean rightReady;
    private List<UserDto> watchers;
    private int watcherCount;
}
