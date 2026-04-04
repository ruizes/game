package com.fivechess.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "player")
@Data
public class User {
    @Id
    @Column(name = "name", length = 30)
    private String name;

    @Column(name = "fileName", length = 50)
    private String fileName;

    @Column(name = "winNum")
    private Integer winNum = 0;

    @Column(name = "loseNum")
    private Integer loseNum = 0;

    @Column(name = "tiedNum")
    private Integer tiedNum = 0;
}
