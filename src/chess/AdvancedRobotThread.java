package chess;

import util.ai.AdvancedChessAI;
import util.ai.Difficulty;
import util.ai.AIAdapter;
import util.ChessImpl;

public class AdvancedRobotThread implements Runnable {
    
    private ChessTable chessTable;
    private AdvancedChessAI ai;
    private Difficulty difficulty;
    private int lastX = -1;
    private int lastY = -1;
    
    public AdvancedRobotThread(ChessTable chessTable, Difficulty difficulty) {
        this.chessTable = chessTable;
        this.difficulty = difficulty;
        this.ai = new AdvancedChessAI(difficulty);
        this.ai.setMyColor(1);
    }
    
    public void setLastMove(int x, int y) {
        this.lastX = x;
        this.lastY = y;
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    @Override
    public void run() {
        chessTable.advancedRobotChess();
    }
    
    public int[] getNextMove() {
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
    
    public AdvancedChessAI getAI() {
        return ai;
    }
}
