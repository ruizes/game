package util.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AdvancedChessAI {
    
    private static final int EMPTY = 0;
    private static final int BLACK = 2;
    private static final int WHITE = 1;
    private static final int BOARD_SIZE = 15;
    
    private static final int SCORE_FIVE = 100000;
    private static final int SCORE_LIVE_FOUR = 10000;
    private static final int SCORE_RUSH_FOUR = 1000;
    private static final int SCORE_LIVE_THREE = 1000;
    private static final int SCORE_SLEEP_THREE = 100;
    private static final int SCORE_LIVE_TWO = 100;
    private static final int SCORE_SLEEP_TWO = 10;
    
    private static final int[][] DIRECTIONS = {
        {1, 0}, {0, 1}, {1, 1}, {1, -1}
    };
    
    private final Difficulty difficulty;
    private final Random random = new Random();
    private int myColor = WHITE;
    private int opponentColor = BLACK;
    private int searchDepth;
    private int nodeCount;
    
    public AdvancedChessAI(Difficulty difficulty) {
        this.difficulty = difficulty;
        switch (difficulty) {
            case EASY:
                searchDepth = 1;
                break;
            case MEDIUM:
                searchDepth = 2;
                break;
            case HARD:
                searchDepth = 3;
                break;
            case PROFESSIONAL:
                searchDepth = 4;
                break;
        }
    }
    
    public void setMyColor(int color) {
        this.myColor = color;
        this.opponentColor = (color == BLACK) ? WHITE : BLACK;
    }
    
    public int[] getBestMove(int[][] board, int lastX, int lastY) {
        nodeCount = 0;
        
        if (isEmpty(board)) {
            return new int[]{7, 7};
        }
        
        if (difficulty == Difficulty.EASY) {
            return getEasyMove(board);
        }
        
        List<int[]> candidates = getCandidateMoves(board);
        
        if (candidates.isEmpty()) {
            if (board[7][7] == EMPTY) {
                return new int[]{7, 7};
            }
            candidates.add(new int[]{7, 7});
        }
        
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = candidates.get(0);
        
        for (int[] move : candidates) {
            int x = move[0];
            int y = move[1];
            if (board[x][y] != EMPTY) continue;
            
            board[x][y] = myColor;
            int score = minimax(board, searchDepth - 1, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
            board[x][y] = EMPTY;
            
            if (difficulty == Difficulty.EASY) {
                score = (int) (score * (0.6 + random.nextDouble() * 0.4));
            } else if (difficulty == Difficulty.MEDIUM) {
                score = (int) (score * (0.8 + random.nextDouble() * 0.2));
            }
            
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            } else if (score == bestScore && random.nextBoolean()) {
                bestMove = move;
            }
        }
        
        return bestMove;
    }
    
    private int[] getEasyMove(int[][] board) {
        List<int[]> candidates = getCandidateMoves(board);
        
        if (candidates.isEmpty()) {
            if (board[7][7] == EMPTY) {
                return new int[]{7, 7};
            }
            return findNearbyMove(board);
        }
        
        List<int[]> killMoves = new ArrayList<>();
        List<int[]> defenseMoves = new ArrayList<>();
        
        for (int[] move : candidates) {
            if (board[move[0]][move[1]] != EMPTY) continue;
            
            board[move[0]][move[1]] = myColor;
            if (checkWin(board, move[0], move[1], myColor)) {
                killMoves.add(move);
            }
            board[move[0]][move[1]] = EMPTY;
            
            board[move[0]][move[1]] = opponentColor;
            if (checkWin(board, move[0], move[1], opponentColor)) {
                defenseMoves.add(move);
            }
            board[move[0]][move[1]] = EMPTY;
        }
        
        if (!killMoves.isEmpty()) {
            if (random.nextDouble() < 0.5) {
                return killMoves.get(random.nextInt(killMoves.size()));
            }
        }
        
        if (!defenseMoves.isEmpty()) {
            if (random.nextDouble() < 0.7) {
                return defenseMoves.get(random.nextInt(defenseMoves.size()));
            }
        }
        
        if (random.nextDouble() < 0.3) {
            List<int[]> allMoves = new ArrayList<>();
            for (int i = 0; i < BOARD_SIZE; i++) {
                for (int j = 0; j < BOARD_SIZE; j++) {
                    if (board[i][j] == EMPTY && hasNeighbor(board, i, j, 2)) {
                        allMoves.add(new int[]{i, j});
                    }
                }
            }
            if (!allMoves.isEmpty()) {
                return allMoves.get(random.nextInt(allMoves.size()));
            }
        }
        
        return candidates.get(random.nextInt(candidates.size()));
    }
    
    private int minimax(int[][] board, int depth, boolean isMax, int alpha, int beta) {
        nodeCount++;
        
        if (depth == 0) {
            return evaluateBoard(board);
        }
        
        List<int[]> candidates = getCandidateMoves(board);
        
        if (candidates.isEmpty()) {
            return evaluateBoard(board);
        }
        
        if (isMax) {
            int maxScore = Integer.MIN_VALUE;
            for (int[] move : candidates) {
                int x = move[0];
                int y = move[1];
                if (board[x][y] != EMPTY) continue;
                
                board[x][y] = myColor;
                
                if (checkWin(board, x, y, myColor)) {
                    board[x][y] = EMPTY;
                    return SCORE_FIVE + depth * 100;
                }
                
                int score = minimax(board, depth - 1, false, alpha, beta);
                board[x][y] = EMPTY;
                
                maxScore = Math.max(maxScore, score);
                alpha = Math.max(alpha, score);
                
                if (beta <= alpha) {
                    break;
                }
            }
            return maxScore;
        } else {
            int minScore = Integer.MAX_VALUE;
            for (int[] move : candidates) {
                int x = move[0];
                int y = move[1];
                if (board[x][y] != EMPTY) continue;
                
                board[x][y] = opponentColor;
                
                if (checkWin(board, x, y, opponentColor)) {
                    board[x][y] = EMPTY;
                    return -SCORE_FIVE - depth * 100;
                }
                
                int score = minimax(board, depth - 1, true, alpha, beta);
                board[x][y] = EMPTY;
                
                minScore = Math.min(minScore, score);
                beta = Math.min(beta, score);
                
                if (beta <= alpha) {
                    break;
                }
            }
            return minScore;
        }
    }
    
    private List<int[]> getCandidateMoves(int[][] board) {
        List<int[]> candidates = new ArrayList<>();
        
        int range = difficulty == Difficulty.EASY ? 2 : 1;
        
        int centerScore = difficulty == Difficulty.PROFESSIONAL ? 10 : 0;
        boolean hasNeighbor = false;
        
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    if (hasNeighbor(board, i, j, range)) {
                        hasNeighbor = true;
                        int score = evaluatePoint(board, i, j);
                        if (difficulty == Difficulty.EASY) {
                            score = score / 2;
                        }
                        if (i == 7 && j == 7) {
                            score += centerScore;
                        }
                        candidates.add(new int[]{i, j, score});
                    }
                }
            }
        }
        
        if (!hasNeighbor && board[7][7] == EMPTY) {
            candidates.add(new int[]{7, 7, 100});
        }
        
        candidates.sort((a, b) -> b[2] - a[2]);
        
        int maxKeep = difficulty == Difficulty.PROFESSIONAL ? 20 : 
                        difficulty == Difficulty.HARD ? 15 : 
                        difficulty == Difficulty.MEDIUM ? 10 : 8;
        
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i < Math.min(maxKeep, candidates.size()); i++) {
            int[] c = candidates.get(i);
            result.add(new int[]{c[0], c[1]});
        }
        
        return result;
    }
    
    private boolean hasNeighbor(int[][] board, int x, int y, int range) {
        int startX = Math.max(0, x - range);
        int endX = Math.min(BOARD_SIZE - 1, x + range);
        int startY = Math.max(0, y - range);
        int endY = Math.min(BOARD_SIZE - 1, y + range);
        
        for (int i = startX; i <= endX; i++) {
            for (int j = startY; j <= endY; j++) {
                if (i == x && j == y) continue;
                if (board[i][j] != EMPTY) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private int evaluatePoint(int[][] board, int x, int y) {
        int myScore = evaluatePointForColor(board, x, y, myColor);
        int opponentScore = evaluatePointForColor(board, x, y, opponentColor);
        
        return Math.max(myScore, opponentScore) * 2 + Math.min(myScore, opponentScore);
    }
    
    private int evaluatePointForColor(int[][] board, int x, int y, int color) {
        int score = 0;
        
        for (int[] dir : DIRECTIONS) {
            int[] line = new int[9];
            for (int i = -4; i <= 4; i++) {
                int nx = x + dir[0] * i;
                int ny = y + dir[1] * i;
                if (nx < 0 || nx >= BOARD_SIZE || ny < 0 || ny >= BOARD_SIZE) {
                    line[i + 4] = -1;
                } else if (i == 0) {
                    line[i + 4] = color;
                } else {
                    line[i + 4] = board[nx][ny];
                }
            }
            score += evaluateLine(line, color);
        }
        
        return score;
    }
    
    private int evaluateLine(int[] line, int color) {
        int opponent = (color == BLACK) ? WHITE : BLACK;
        
        int left = 4, right = 4;
        int count = 1;
        int leftBlock = 0, rightBlock = 0;
        
        for (int i = 3; i >= 0; i--) {
            if (line[i] == color) {
                left = i;
                count++;
            } else if (line[i] == EMPTY) {
                left = i;
                break;
            } else if (line[i] == opponent || line[i] == -1) {
                leftBlock = 1;
                break;
            }
        }
        
        for (int i = 5; i <= 8; i++) {
            if (line[i] == color) {
                right = i;
                count++;
            } else if (line[i] == EMPTY) {
                right = i;
                break;
            } else if (line[i] == opponent || line[i] == -1) {
                rightBlock = 1;
                break;
            }
        }
        
        if (count >= 5) {
            return SCORE_FIVE;
        }
        
        boolean leftEmpty = line[left] == EMPTY;
        boolean rightEmpty = line[right] == EMPTY;
        
        if (leftBlock == 1 && rightBlock == 1) {
            return 0;
        }
        
        if (count == 4) {
            if (leftEmpty && rightEmpty) {
                return SCORE_LIVE_FOUR;
            } else {
                return SCORE_RUSH_FOUR;
            }
        }
        
        if (count == 3) {
            if (leftEmpty && rightEmpty) {
                return SCORE_LIVE_THREE;
            } else {
                return SCORE_SLEEP_THREE;
            }
        }
        
        if (count == 2) {
            if (leftEmpty && rightEmpty) {
                return SCORE_LIVE_TWO;
            } else {
                return SCORE_SLEEP_TWO;
            }
        }
        
        return 0;
    }
    
    private int evaluateBoard(int[][] board) {
        int myScore = 0;
        int opponentScore = 0;
        
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == myColor) {
                    myScore += evaluatePointForColor(board, i, j, myColor);
                } else if (board[i][j] == opponentColor) {
                    opponentScore += evaluatePointForColor(board, i, j, opponentColor);
                }
            }
        }
        
        return myScore - opponentScore;
    }
    
    public boolean checkWin(int[][] board, int x, int y, int color) {
        for (int[] dir : DIRECTIONS) {
            int count = 1;
            
            for (int i = 1; i < 5; i++) {
                int nx = x + dir[0] * i;
                int ny = y + dir[1] * i;
                if (nx >= 0 && nx < BOARD_SIZE && ny >= 0 && ny < BOARD_SIZE && board[nx][ny] == color) {
                    count++;
                } else {
                    break;
                }
            }
            
            for (int i = 1; i < 5; i++) {
                int nx = x - dir[0] * i;
                int ny = y - dir[1] * i;
                if (nx >= 0 && nx < BOARD_SIZE && ny >= 0 && ny < BOARD_SIZE && board[nx][ny] == color) {
                    count++;
                } else {
                    break;
                }
            }
            
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isEmpty(int[][] board) {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] != EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
    
    private int[] findNearbyMove(int[][] board) {
        for (int i = 3; i < 12; i++) {
            for (int j = 3; j < 12; j++) {
                if (board[i][j] == EMPTY) {
                    return new int[]{i, j};
                }
            }
        }
        return new int[]{7, 7};
    }
}
