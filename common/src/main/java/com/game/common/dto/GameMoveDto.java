package com.game.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameMoveDto implements Serializable {
    private int roomId;
    private boolean isLeft;
    private int x;
    private int y;
    private int[][] chess;
    private boolean backChess;
}
