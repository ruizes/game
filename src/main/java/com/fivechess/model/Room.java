package com.fivechess.model;

import lombok.Data;

@Data
public class Room {
    private Integer id;
    private String player1;
    private String player2;
    private String status;
    private Integer currentPlayer;
    private String[][] board;
    private boolean gameStarted;

    public static final String IDLE = "IDLE";
    public static final String WAITING = "WAITING";
    public static final String PLAYING = "PLAYING";

    public Room(Integer id) {
        this.id = id;
        this.status = IDLE;
        this.board = new String[15][15];
        this.gameStarted = false;
        this.currentPlayer = 1;
    }

    public void reset() {
        this.player1 = null;
        this.player2 = null;
        this.status = IDLE;
        this.board = new String[15][15];
        this.gameStarted = false;
        this.currentPlayer = 1;
    }

    public boolean isFull() {
        return player1 != null && player2 != null;
    }

    public boolean isEmpty() {
        return player1 == null && player2 == null;
    }

    public void addPlayer(String username) {
        if (player1 == null) {
            player1 = username;
            status = WAITING;
        } else if (player2 == null) {
            player2 = username;
            status = PLAYING;
            gameStarted = true;
        }
    }

    public void removePlayer(String username) {
        if (player1 != null && player1.equals(username)) {
            player1 = null;
        } else if (player2 != null && player2.equals(username)) {
            player2 = null;
        }
        if (isEmpty()) {
            reset();
        } else {
            status = WAITING;
            gameStarted = false;
        }
    }

    public Integer getPlayerNumber(String username) {
        if (player1 != null && player1.equals(username)) {
            return 1;
        } else if (player2 != null && player2.equals(username)) {
            return 2;
        }
        return null;
    }

    public String getOtherPlayer(String username) {
        if (player1 != null && player1.equals(username)) {
            return player2;
        } else if (player2 != null && player2.equals(username)) {
            return player1;
        }
        return null;
    }
}
