package com.game.common.dto;

import com.game.common.constant.GameResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameOverDto implements Serializable {
    private int roomId;
    private boolean isLeftWinner;
    private GameResult result;
}
