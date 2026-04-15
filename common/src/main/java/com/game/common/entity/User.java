package com.game.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {
    
    private String name;
    private String fileName;
    private int winNum;
    private int loseNum;
    private int tiedNum;
    
    public User(String name) {
        this.name = name;
        this.fileName = "resource/photo/1.jpg";
        this.winNum = 0;
        this.loseNum = 0;
        this.tiedNum = 0;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (!(obj instanceof User)) return false;
        User user = (User) obj;
        return this.name.equals(user.name);
    }
    
    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}
