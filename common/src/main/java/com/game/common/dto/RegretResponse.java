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
public class RegretResponse implements Serializable {
    private int roomId;
    private boolean isLeft;
    private boolean agreed;
}
