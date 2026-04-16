package com.game.common.dto;

import com.game.common.constant.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameMessage<T> implements Serializable {
    
    private MessageType type;
    private LocalDateTime timestamp;
    private T payload;
    
    public static <T> GameMessage<T> of(MessageType type, T payload) {
        return GameMessage.<T>builder()
                .type(type)
                .timestamp(LocalDateTime.now())
                .payload(payload)
                .build();
    }
    
    public static GameMessage<Void> of(MessageType type) {
        return GameMessage.<Void>builder()
                .type(type)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
