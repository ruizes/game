package util.game;

public enum GameType {
    FIVE_IN_A_ROW("五子棋", 15),
    GO("围棋", 19);
    
    private final String name;
    private final int boardSize;
    
    GameType(String name, int boardSize) {
        this.name = name;
        this.boardSize = boardSize;
    }
    
    public String getName() {
        return name;
    }
    
    public int getBoardSize() {
        return boardSize;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
