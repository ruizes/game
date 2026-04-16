package chess;

import util.game.GoGame;
import util.AudioPlayer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

public class GoPanel extends JPanel {
    
    private static final int BOARD_SIZE = 19;
    private static final int CELL_SIZE = 27;
    private static final int MARGIN = 20;
    private static final int PANEL_SIZE = MARGIN * 2 + CELL_SIZE * (BOARD_SIZE - 1);
    
    private GoGame game;
    private GoRoom room;
    private int[] lastMove;
    private int[] markPoint;
    private AudioPlayer audioPlayer = new AudioPlayer("resource/audio/down.wav");
    private AudioPlayer audioStopPlayer = new AudioPlayer("resource/audio/stop.wav");
    
    private boolean isAI = true;
    private boolean isThinking = false;
    private boolean gameOver = false;
    
    public GoPanel(GoRoom room, boolean isAI) {
        this.room = room;
        this.isAI = isAI;
        this.game = new GoGame(BOARD_SIZE);
        initPanel();
    }
    
    private void initPanel() {
        setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE));
        setLayout(null);
        setBackground(new Color(220, 179, 120));
        addMouseListener(new MouseHandler());
    }
    
    public GoGame getGame() {
        return game;
    }
    
    public void setMark(int x, int y) {
        this.markPoint = new int[]{x, y};
    }
    
    public void resetGame() {
        game.initGame();
        lastMove = null;
        markPoint = null;
        gameOver = false;
        isThinking = false;
        repaint();
    }
    
    public void undo() {
        if (game.undo()) {
            if (isAI) {
                game.undo();
            }
            lastMove = game.getLastMove();
            markPoint = null;
            repaint();
        }
    }
    
    public void pass() {
        if (gameOver) return;
        game.pass();
        lastMove = null;
        repaint();
        
        if (game.isGameOver()) {
            endGame();
        } else if (isAI) {
            makeAIMove();
        }
        
        room.updateStatus();
    }
    
    private void endGame() {
        gameOver = true;
        int[] score = game.calculateScore();
        String message = "游戏结束！\n" +
                        "黑方: " + score[0] + " 目\n" +
                        "白方: " + score[1] + " 目（含贴目6.5）\n" +
                        (score[0] > score[1] ? "黑方胜！" : "白方胜！");
        
        JOptionPane.showMessageDialog(this, message, "游戏结束", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void makeAIMove() {
        if (gameOver) return;
        
        isThinking = true;
        room.updateStatus();
        
        new Thread(() -> {
            try {
                Thread.sleep(500);
                
                int[][] board = game.getBoard();
                int[] move = findAIMove(board);
                
                if (move != null) {
                    SwingUtilities.invokeLater(() -> {
                        if (game.placeStone(move[0], move[1])) {
                            lastMove = new int[]{move[0], move[1], game.getCurrentPlayer() == GoGame.BLACK ? GoGame.WHITE : GoGame.BLACK};
                            markPoint = new int[]{move[0], move[1]};
                            repaint();
                            audioPlayer.run();
                            room.updateStatus();
                        }
                        isThinking = false;
                        room.updateStatus();
                    });
                } else {
                    game.pass();
                    isThinking = false;
                    SwingUtilities.invokeLater(() -> {
                        repaint();
                        room.updateStatus();
                        if (game.isGameOver()) {
                            endGame();
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                isThinking = false;
                SwingUtilities.invokeLater(() -> room.updateStatus());
            }
        }).start();
    }
    
    private int[] findAIMove(int[][] board) {
        ArrayList candidates = new ArrayList();
        
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] != GoGame.EMPTY) continue;
                
                boolean hasNeighbor = false;
                for (int di = -2; di <= 2; di++) {
                    for (int dj = -2; dj <= 2; dj++) {
                        int ni = i + di;
                        int nj = j + dj;
                        if (ni >= 0 && ni < BOARD_SIZE && nj >= 0 && nj < BOARD_SIZE) {
                            if (board[ni][nj] != GoGame.EMPTY) {
                                hasNeighbor = true;
                                break;
                            }
                        }
                    }
                    if (hasNeighbor) break;
                }
                
                if (hasNeighbor || (i >= 3 && i <= 15 && j >= 3 && j <= 15)) {
                    GoGame tempGame = new GoGame(BOARD_SIZE);
                    for (int x = 0; x < BOARD_SIZE; x++) {
                        for (int y = 0; y < BOARD_SIZE; y++) {
                            if (board[x][y] != GoGame.EMPTY) {
                                tempGame.placeStone(x, y);
                            }
                        }
                    }
                    
                    if (tempGame.placeStone(i, j)) {
                        candidates.add(new int[]{i, j});
                    }
                }
            }
        }
        
        if (candidates.isEmpty()) {
            int[][] corners = {{3, 3}, {3, 15}, {15, 3}, {15, 15},
                               {9, 3}, {3, 9}, {9, 15}, {15, 9},
                               {9, 9}};
            for (int[] corner : corners) {
                if (board[corner[0]][corner[1]] == GoGame.EMPTY) {
                    candidates.add(corner);
                }
            }
        }
        
        if (!candidates.isEmpty()) {
            return (int[]) candidates.get((int) (Math.random() * candidates.size()));
        }
        
        return null;
    }
    
    public class MouseHandler extends MouseAdapter {
        public void mousePressed(MouseEvent event) {
            if (gameOver || isThinking) return;
            
            int x = event.getX();
            int y = event.getY();
            
            int col = Math.round((float) (x - MARGIN) / CELL_SIZE);
            int row = Math.round((float) (y - MARGIN) / CELL_SIZE);
            
            if (col < 0 || col >= BOARD_SIZE || row < 0 || row >= BOARD_SIZE) {
                return;
            }
            
            int pixelX = MARGIN + col * CELL_SIZE;
            int pixelY = MARGIN + row * CELL_SIZE;
            if (Math.abs(x - pixelX) > CELL_SIZE / 2 || Math.abs(y - pixelY) > CELL_SIZE / 2) {
                return;
            }
            
            if (game.placeStone(col, row)) {
                lastMove = new int[]{col, row, game.getCurrentPlayer() == GoGame.BLACK ? GoGame.WHITE : GoGame.BLACK};
                markPoint = new int[]{col, row};
                repaint();
                audioPlayer.run();
                room.updateStatus();
                
                if (isAI && !game.isGameOver()) {
                    makeAIMove();
                }
            } else {
                audioStopPlayer.run();
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2.setColor(new Color(220, 179, 120));
        g2.fillRect(0, 0, getWidth(), getHeight());
        
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1));
        
        for (int i = 0; i < BOARD_SIZE; i++) {
            g2.drawLine(MARGIN, MARGIN + i * CELL_SIZE, 
                       MARGIN + (BOARD_SIZE - 1) * CELL_SIZE, MARGIN + i * CELL_SIZE);
            g2.drawLine(MARGIN + i * CELL_SIZE, MARGIN,
                       MARGIN + i * CELL_SIZE, MARGIN + (BOARD_SIZE - 1) * CELL_SIZE);
        }
        
        int[] starPoints = {3, 9, 15};
        g2.setStroke(new BasicStroke(3));
        for (int i : starPoints) {
            for (int j : starPoints) {
                int cx = MARGIN + i * CELL_SIZE;
                int cy = MARGIN + j * CELL_SIZE;
                g2.fillOval(cx - 3, cy - 3, 6, 6);
            }
        }
        
        int[][] board = game.getBoard();
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] != GoGame.EMPTY) {
                    int cx = MARGIN + i * CELL_SIZE;
                    int cy = MARGIN + j * CELL_SIZE;
                    int radius = CELL_SIZE / 2 - 2;
                    
                    if (board[i][j] == GoGame.BLACK) {
                        GradientPaint gp = new GradientPaint(
                            cx - radius, cy - radius, Color.DARK_GRAY,
                            cx + radius, cy + radius, Color.BLACK);
                        g2.setPaint(gp);
                    } else {
                        GradientPaint gp = new GradientPaint(
                            cx - radius, cy - radius, Color.WHITE,
                            cx + radius, cy + radius, Color.LIGHT_GRAY);
                        g2.setPaint(gp);
                    }
                    
                    Ellipse2D.Double stone = new Ellipse2D.Double(
                        cx - radius, cy - radius, 2 * radius, 2 * radius);
                    g2.fill(stone);
                    
                    g2.setColor(board[i][j] == GoGame.BLACK ? Color.WHITE : Color.BLACK);
                    g2.setStroke(new BasicStroke(1));
                    g2.draw(stone);
                    
                    if (markPoint != null && markPoint[0] == i && markPoint[1] == j) {
                        g2.setColor(Color.RED);
                        g2.setStroke(new BasicStroke(2));
                        int markerSize = 6;
                        g2.drawLine(cx - markerSize, cy, cx + markerSize, cy);
                        g2.drawLine(cx, cy - markerSize, cx, cy + markerSize);
                    }
                }
            }
        }
        
        g2.setFont(new Font("宋体", Font.PLAIN, 10));
        g2.setColor(Color.BLACK);
        for (int i = 0; i < BOARD_SIZE; i++) {
            String label = String.valueOf(BOARD_SIZE - i);
            FontMetrics fm = g2.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g2.drawString(label, 5, MARGIN + i * CELL_SIZE + fm.getAscent() / 2 - 1);
            g2.drawString(label, getWidth() - 5 - labelWidth, MARGIN + i * CELL_SIZE + fm.getAscent() / 2 - 1);
        }
        
        for (int i = 0; i < BOARD_SIZE; i++) {
            char c = (char) ('A' + i);
            if (c >= 'I') c++;
            String label = String.valueOf(c);
            FontMetrics fm = g2.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g2.drawString(label, MARGIN + i * CELL_SIZE - labelWidth / 2, 12);
            g2.drawString(label, MARGIN + i * CELL_SIZE - labelWidth / 2, getHeight() - 3);
        }
    }
    
    public boolean isThinking() {
        return isThinking;
    }
}
