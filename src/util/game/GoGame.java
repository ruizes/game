package util.game;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

public class GoGame {
    
    public static final int EMPTY = 0;
    public static final int BLACK = 1;
    public static final int WHITE = 2;
    
    private final int boardSize;
    private int[][] board;
    private int currentPlayer;
    private int[] lastMove;
    private int[] koPoint;
    private int blackCaptures;
    private int whiteCaptures;
    private Stack<int[][]> history;
    private Stack<int[]> moveHistory;
    private boolean gameOver;
    private boolean[][][] deadStones;
    private int passCount;
    
    public GoGame() {
        this(19);
    }
    
    public GoGame(int boardSize) {
        this.boardSize = boardSize;
        initGame();
    }
    
    public void initGame() {
        board = new int[boardSize][boardSize];
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                board[i][j] = EMPTY;
            }
        }
        currentPlayer = BLACK;
        lastMove = null;
        koPoint = null;
        blackCaptures = 0;
        whiteCaptures = 0;
        history = new Stack<>();
        moveHistory = new Stack<>();
        gameOver = false;
        deadStones = new boolean[boardSize][boardSize][3];
        passCount = 0;
    }
    
    public int getBoardSize() {
        return boardSize;
    }
    
    public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    public int[][] getBoard() {
        int[][] copy = new int[boardSize][boardSize];
        for (int i = 0; i < boardSize; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, boardSize);
        }
        return copy;
    }
    
    public int[] getLastMove() {
        return lastMove;
    }
    
    public int getBlackCaptures() {
        return blackCaptures;
    }
    
    public int getWhiteCaptures() {
        return whiteCaptures;
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public boolean placeStone(int x, int y) {
        if (gameOver) {
            return false;
        }
        
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return false;
        }
        
        if (board[x][y] != EMPTY) {
            return false;
        }
        
        if (koPoint != null && koPoint[0] == x && koPoint[1] == y) {
            return false;
        }
        
        int[][] savedBoard = saveBoard();
        
        board[x][y] = currentPlayer;
        
        int opponent = (currentPlayer == BLACK) ? WHITE : BLACK;
        
        List<int[]> captured = new ArrayList<>();
        for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize) {
                if (board[nx][ny] == opponent) {
                    if (getLiberties(nx, ny) == 0) {
                        captured.addAll(captureGroup(nx, ny));
                    }
                }
            }
        }
        
        if (getLiberties(x, y) == 0) {
            restoreBoard(savedBoard);
            return false;
        }
        
        if (captured.size() == 1 && isKo(savedBoard, captured.get(0))) {
            koPoint = captured.get(0);
        } else {
            koPoint = null;
        }
        
        if (currentPlayer == BLACK) {
            blackCaptures += captured.size();
        } else {
            whiteCaptures += captured.size();
        }
        
        history.push(savedBoard);
        lastMove = new int[]{x, y, currentPlayer};
        moveHistory.push(lastMove);
        passCount = 0;
        
        currentPlayer = (currentPlayer == BLACK) ? WHITE : BLACK;
        
        return true;
    }
    
    public boolean pass() {
        if (gameOver) {
            return false;
        }
        
        history.push(saveBoard());
        lastMove = null;
        moveHistory.push(null);
        passCount++;
        
        if (passCount >= 2) {
            gameOver = true;
        }
        
        currentPlayer = (currentPlayer == BLACK) ? WHITE : BLACK;
        
        return true;
    }
    
    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        
        int[][] prevBoard = history.pop();
        restoreBoard(prevBoard);
        moveHistory.pop();
        
        if (!moveHistory.isEmpty()) {
            lastMove = moveHistory.peek();
        } else {
            lastMove = null;
        }
        
        currentPlayer = (history.size() % 2 == 0) ? BLACK : WHITE;
        
        if (passCount > 0) {
            passCount--;
        }
        
        gameOver = false;
        
        return true;
    }
    
    public void markDeadStone(int x, int y) {
        if (board[x][y] != EMPTY) {
            deadStones[x][y][board[x][y]] = !deadStones[x][y][board[x][y]];
        }
    }
    
    public boolean isDeadStone(int x, int y) {
        if (board[x][y] == EMPTY) return false;
        return deadStones[x][y][board[x][y]];
    }
    
    public int[] calculateScore() {
        int blackTerritory = 0;
        int whiteTerritory = 0;
        boolean[][] visited = new boolean[boardSize][boardSize];
        
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (!visited[i][j] && (board[i][j] == EMPTY || deadStones[i][j][board[i][j]])) {
                    TerritoryInfo info = floodFillTerritory(i, j, visited);
                    if (info.owner == BLACK) {
                        blackTerritory += info.size;
                    } else if (info.owner == WHITE) {
                        whiteTerritory += info.size;
                    }
                }
            }
        }
        
        int blackStones = 0;
        int whiteStones = 0;
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (board[i][j] == BLACK && !deadStones[i][j][BLACK]) {
                    blackStones++;
                } else if (board[i][j] == WHITE && !deadStones[i][j][WHITE]) {
                    whiteStones++;
                } else if (board[i][j] == BLACK && deadStones[i][j][BLACK]) {
                    whiteTerritory++;
                } else if (board[i][j] == WHITE && deadStones[i][j][WHITE]) {
                    blackTerritory++;
                }
            }
        }
        
        double komi = 6.5;
        
        double blackScore = blackStones + blackTerritory;
        double whiteScore = whiteStones + whiteTerritory + komi;
        
        return new int[]{(int) blackScore, (int) Math.round(whiteScore)};
    }
    
    private TerritoryInfo floodFillTerritory(int startX, int startY, boolean[][] visited) {
        List<int[]> territory = new ArrayList<>();
        Set<Integer> borderColors = new HashSet<>();
        
        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{startX, startY});
        
        while (!stack.isEmpty()) {
            int[] pos = stack.pop();
            int x = pos[0];
            int y = pos[1];
            
            if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) continue;
            if (visited[x][y]) continue;
            
            int color = board[x][y];
            if (color != EMPTY && !deadStones[x][y][color]) {
                borderColors.add(color);
                continue;
            }
            
            visited[x][y] = true;
            territory.add(new int[]{x, y});
            
            for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                stack.push(new int[]{x + dir[0], y + dir[1]});
            }
        }
        
        int owner = EMPTY;
        if (borderColors.size() == 1) {
            owner = borderColors.iterator().next();
        }
        
        return new TerritoryInfo(territory.size(), owner);
    }
    
    private int getLiberties(int x, int y) {
        int color = board[x][y];
        if (color == EMPTY) return 0;
        
        boolean[][] visited = new boolean[boardSize][boardSize];
        Set<String> liberties = new HashSet<>();
        
        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{x, y});
        visited[x][y] = true;
        
        while (!stack.isEmpty()) {
            int[] pos = stack.pop();
            int cx = pos[0];
            int cy = pos[1];
            
            for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];
                
                if (nx < 0 || nx >= boardSize || ny < 0 || ny >= boardSize) continue;
                if (visited[nx][ny]) continue;
                
                if (board[nx][ny] == EMPTY) {
                    liberties.add(nx + "," + ny);
                } else if (board[nx][ny] == color) {
                    visited[nx][ny] = true;
                    stack.push(new int[]{nx, ny});
                }
            }
        }
        
        return liberties.size();
    }
    
    private List<int[]> captureGroup(int x, int y) {
        int color = board[x][y];
        List<int[]> captured = new ArrayList<>();
        
        boolean[][] visited = new boolean[boardSize][boardSize];
        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{x, y});
        visited[x][y] = true;
        
        while (!stack.isEmpty()) {
            int[] pos = stack.pop();
            int cx = pos[0];
            int cy = pos[1];
            
            board[cx][cy] = EMPTY;
            captured.add(new int[]{cx, cy});
            
            for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];
                
                if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize) {
                    if (!visited[nx][ny] && board[nx][ny] == color) {
                        visited[nx][ny] = true;
                        stack.push(new int[]{nx, ny});
                    }
                }
            }
        }
        
        return captured;
    }
    
    private boolean isKo(int[][] prevBoard, int[] capturePos) {
        if (history.size() < 2) return false;
        
        int[][] prevPrevBoard = history.get(history.size() - 2);
        
        boolean same = true;
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (board[i][j] != prevPrevBoard[i][j]) {
                    same = false;
                    break;
                }
            }
            if (!same) break;
        }
        
        return same;
    }
    
    private int[][] saveBoard() {
        int[][] copy = new int[boardSize][boardSize];
        for (int i = 0; i < boardSize; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, boardSize);
        }
        return copy;
    }
    
    private void restoreBoard(int[][] savedBoard) {
        for (int i = 0; i < boardSize; i++) {
            System.arraycopy(savedBoard[i], 0, board[i], 0, boardSize);
        }
    }
    
    public static String getColorName(int color) {
        switch (color) {
            case BLACK: return "黑";
            case WHITE: return "白";
            default: return "空";
        }
    }
    
    private static class TerritoryInfo {
        int size;
        int owner;
        
        TerritoryInfo(int size, int owner) {
            this.size = size;
            this.owner = owner;
        }
    }
}
