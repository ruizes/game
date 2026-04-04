package com.fivechess.model;

import lombok.Data;

@Data
public class Message {
    private String type;
    private String username;
    private Object data;

    public Message() {
    }

    public Message(String type, String username, Object data) {
        this.type = type;
        this.username = username;
        this.data = data;
    }
}
