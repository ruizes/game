package util.ai;

import util.ChessImpl;

public class AIAdapter {
    
    private AdvancedChessAI ai;
    private Difficulty difficulty;
    private int myColor = 1;
    
    public AIAdapter(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.ai = new AdvancedChessAI(difficulty);
    }
    
    public void setMyColor(int color) {
        this.myColor = color;
        ai.setMyColor(color);
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    public int[] getNextMove(int lastX, int lastY) {
        int[][] board = new int[15][15];
        for (int i = 0; i < 15; i++) {
            for (int j = 0; j < 15; j++) {
                board[i][j] = ChessImpl.chess[i][j];
            }
        }
        
        int[] move = ai.getBestMove(board, lastX, lastY);
        
        try {
            Thread.sleep(difficulty.getThinkingTime());
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        return move;
    }
    
    public static int[][] copyBoard(int[][] source) {
        int[][] copy = new int[15][15];
        for (int i = 0; i < 15; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, 15);
        }
        return copy;
    }
}
