package com.game.client.ui;

import com.game.client.core.GameWebSocketClient;
import com.game.client.core.SwingInvoke;
import com.game.common.constant.GameResult;
import com.game.common.constant.RoomStatus;
import com.game.common.dto.*;
import com.game.common.entity.User;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

@Slf4j
public class GameRoomFrame extends JFrame implements GameCallback {
    
    private final JFrame parentFrame;
    private final User currentUser;
    private final GameWebSocketClient client;
    
    private final int roomId;
    private final boolean isLeft;
    private final boolean isWatcher;
    
    private boolean gameStarted = false;
    private boolean canPlay = false;
    private int[][] chessBoard = new int[15][15];
    private int moveCount = 0;
    
    private ChessPanel chessPanel;
    private JTextArea chatArea;
    private JTextField chatInput;
    private JLabel leftPlayerLabel;
    private JLabel rightPlayerLabel;
    private JLabel watcherCountLabel;
    private JButton readyBtn;
    private JButton regretBtn;
    private JButton surrenderBtn;
    
    private UserDto leftPlayer;
    private UserDto rightPlayer;
    private List<UserDto> watchers;
    
    public GameRoomFrame(JFrame parentFrame, Integer roomId, Boolean isLeft, boolean isWatcher, User user) {
        this.parentFrame = parentFrame;
        this.currentUser = user;
        this.client = GameWebSocketClient.getInstance();
        this.client.setCallback(this);
        
        this.roomId = roomId != null ? roomId : -1;
        this.isLeft = isLeft != null && isLeft;
        this.isWatcher = isWatcher;
        
        initUI();
    }
    
    public GameRoomFrame(HomeFrame homeFrame, Integer roomId, Boolean isLeft, boolean isRobot) {
        this.parentFrame = homeFrame;
        this.currentUser = new User("玩家");
        this.client = null;
        
        this.roomId = -1;
        this.isLeft = true;
        this.isWatcher = false;
        
        initUI();
        initRobotGame();
    }
    
    private void initUI() {
        String title = "五子棋" + (isWatcher ? " - 观战模式" : "");
        setTitle(title);
        setSize(1000, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon("resource/imag/logo.png").getImage());
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Image image = new ImageIcon("resource/imag/room.png").getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        mainPanel.setLayout(null);
        add(mainPanel);
        
        JPanel leftPlayerPanel = createPlayerPanel(true);
        leftPlayerPanel.setBounds(10, 78, 180, 290);
        mainPanel.add(leftPlayerPanel);
        
        JPanel rightPlayerPanel = createPlayerPanel(false);
        rightPlayerPanel.setBounds(10, 408, 180, 290);
        mainPanel.add(rightPlayerPanel);
        
        chessPanel = new ChessPanel();
        chessPanel.setBounds(215, 100, 545, 545);
        mainPanel.add(chessPanel);
        
        JPanel chatPanel = createChatPanel();
        chatPanel.setBounds(778, 100, 222, 658);
        mainPanel.add(chatPanel);
        
        JPanel buttonPanel = createButtonPanel();
        buttonPanel.setBounds(215, 670, 545, 40);
        mainPanel.add(buttonPanel);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitRoom();
            }
        });
        
        setVisible(true);
    }
    
    private JPanel createPlayerPanel(boolean isTop) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(null);
        
        JLabel avatarLabel = new JLabel();
        avatarLabel.setBounds(62, 35, 70, 70);
        avatarLabel.setIcon(new ImageIcon("resource/imag/kong.png"));
        panel.add(avatarLabel);
        
        JLabel nameLabel = new JLabel();
        nameLabel.setBounds(85, 110, 100, 30);
        nameLabel.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(nameLabel);
        
        JLabel winLabel = new JLabel("胜: 0");
        winLabel.setBounds(85, 150, 60, 25);
        panel.add(winLabel);
        
        JLabel loseLabel = new JLabel("败: 0");
        loseLabel.setBounds(85, 180, 60, 25);
        panel.add(loseLabel);
        
        JLabel readyLabel = new JLabel();
        readyLabel.setBounds(135, 53, 40, 40);
        readyLabel.setIcon(new ImageIcon("resource/imag/ready.png"));
        readyLabel.setVisible(false);
        panel.add(readyLabel);
        
        if (isTop) {
            leftPlayerLabel = nameLabel;
        } else {
            rightPlayerLabel = nameLabel;
        }
        
        return panel;
    }
    
    private JPanel createChatPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(null);
        
        JLabel title = new JLabel("房间聊天");
        title.setBounds(70, 10, 80, 25);
        title.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(title);
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setOpaque(false);
        chatArea.setLineWrap(true);
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBounds(10, 40, 200, 450);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        panel.add(scrollPane);
        
        chatInput = new JTextField();
        chatInput.setBounds(10, 500, 130, 25);
        chatInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendRoomChat();
                }
            }
        });
        panel.add(chatInput);
        
        JButton sendBtn = new JButton("发送");
        sendBtn.setBounds(145, 500, 55, 25);
        sendBtn.addActionListener(e -> sendRoomChat());
        panel.add(sendBtn);
        
        watcherCountLabel = new JLabel("观战者: 0人");
        watcherCountLabel.setBounds(10, 540, 150, 25);
        watcherCountLabel.setForeground(Color.BLUE);
        panel.add(watcherCountLabel);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));
        
        if (!isWatcher && roomId >= 0) {
            readyBtn = new JButton("准备");
            readyBtn.addActionListener(e -> toggleReady());
            panel.add(readyBtn);
            
            regretBtn = new JButton("悔棋");
            regretBtn.setEnabled(false);
            regretBtn.addActionListener(e -> requestRegret());
            panel.add(regretBtn);
            
            surrenderBtn = new JButton("认输");
            surrenderBtn.setEnabled(false);
            surrenderBtn.addActionListener(e -> surrender());
            panel.add(surrenderBtn);
        }
        
        JButton exitBtn = new JButton("退出");
        exitBtn.addActionListener(e -> {
            exitRoom();
            parentFrame.setVisible(true);
            dispose();
        });
        panel.add(exitBtn);
        
        return panel;
    }
    
    private void toggleReady() {
        if (client != null && roomId >= 0) {
            boolean newReady = readyBtn.getText().equals("准备");
            client.setReady(roomId, isLeft, newReady);
            readyBtn.setText(newReady ? "取消准备" : "准备");
        }
    }
    
    private void requestRegret() {
        if (client != null && roomId >= 0) {
            int result = JOptionPane.showConfirmDialog(this, 
                    "确定要请求悔棋吗？", "悔棋请求", 
                    JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                client.sendRegretRequest(roomId, isLeft);
            }
        }
    }
    
    private void surrender() {
        if (client != null && roomId >= 0) {
            int result = JOptionPane.showConfirmDialog(this, 
                    "确定要认输吗？", "认输", 
                    JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                client.sendSurrender();
            }
        }
    }
    
    private void sendRoomChat() {
        String content = chatInput.getText().trim();
        if (!content.isEmpty() && client != null && roomId >= 0) {
            client.sendRoomChat(roomId, currentUser.getName(), content);
            chatInput.setText("");
        }
    }
    
    private void exitRoom() {
        if (client != null && roomId >= 0) {
            if (isWatcher) {
                client.exitWatch();
            } else {
                client.exitRoom();
            }
        }
    }
    
    private void initRobotGame() {
        gameStarted = true;
        canPlay = true;
    }
    
    private void resetGame() {
        gameStarted = false;
        canPlay = false;
        chessBoard = new int[15][15];
        moveCount = 0;
        chessPanel.repaint();
        
        if (readyBtn != null) {
            readyBtn.setText("准备");
        }
        if (regretBtn != null) {
            regretBtn.setEnabled(false);
        }
        if (surrenderBtn != null) {
            surrenderBtn.setEnabled(false);
        }
    }
    
    private class ChessPanel extends JPanel {
        
        private static final int CELL_SIZE = 35;
        private static final int MARGIN = 30;
        
        public ChessPanel() {
            setOpaque(false);
            
            if (!isWatcher) {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (!canPlay || !gameStarted) {
                            return;
                        }
                        
                        int x = (e.getX() - MARGIN + CELL_SIZE / 2) / CELL_SIZE;
                        int y = (e.getY() - MARGIN + CELL_SIZE / 2) / CELL_SIZE;
                        
                        if (x >= 0 && x < 15 && y >= 0 && y < 15 && chessBoard[x][y] == 0) {
                            placePiece(x, y);
                        }
                    }
                });
            }
        }
        
        private void placePiece(int x, int y) {
            int color = isLeft ? 1 : 2;
            chessBoard[x][y] = color;
            moveCount++;
            
            if (client != null && roomId >= 0) {
                client.sendMove(roomId, isLeft, x, y, chessBoard);
            }
            
            canPlay = false;
            repaint();
            
            if (checkWin(x, y, color)) {
                handleWin();
            }
        }
        
        private boolean checkWin(int x, int y, int color) {
            int[][] directions = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
            
            for (int[] dir : directions) {
                int count = 1;
                
                for (int i = 1; i < 5; i++) {
                    int nx = x + dir[0] * i;
                    int ny = y + dir[1] * i;
                    if (nx >= 0 && nx < 15 && ny >= 0 && ny < 15 && chessBoard[nx][ny] == color) {
                        count++;
                    } else {
                        break;
                    }
                }
                
                for (int i = 1; i < 5; i++) {
                    int nx = x - dir[0] * i;
                    int ny = y - dir[1] * i;
                    if (nx >= 0 && nx < 15 && ny >= 0 && ny < 15 && chessBoard[nx][ny] == color) {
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
        
        private void handleWin() {
            gameStarted = false;
            
            if (client != null && roomId >= 0) {
                client.sendGameOver(roomId, isLeft);
            }
            
            SwingInvoke.invokeLater(() -> {
                JOptionPane.showMessageDialog(GameRoomFrame.this,
                        "恭喜你获胜！", "游戏结束", JOptionPane.INFORMATION_MESSAGE);
                resetGame();
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2d.setColor(Color.BLACK);
            for (int i = 0; i < 15; i++) {
                g2d.drawLine(MARGIN, MARGIN + i * CELL_SIZE, 
                            MARGIN + 14 * CELL_SIZE, MARGIN + i * CELL_SIZE);
                g2d.drawLine(MARGIN + i * CELL_SIZE, MARGIN,
                            MARGIN + i * CELL_SIZE, MARGIN + 14 * CELL_SIZE);
            }
            
            int[] starPoints = {3, 7, 11};
            for (int x : starPoints) {
                for (int y : starPoints) {
                    g2d.fillOval(MARGIN + x * CELL_SIZE - 4, 
                                MARGIN + y * CELL_SIZE - 4, 8, 8);
                }
            }
            
            for (int x = 0; x < 15; x++) {
                for (int y = 0; y < 15; y++) {
                    if (chessBoard[x][y] != 0) {
                        int px = MARGIN + x * CELL_SIZE - 15;
                        int py = MARGIN + y * CELL_SIZE - 15;
                        
                        if (chessBoard[x][y] == 1) {
                            g2d.setColor(Color.BLACK);
                        } else {
                            g2d.setColor(Color.WHITE);
                        }
                        
                        g2d.fillOval(px, py, 30, 30);
                        
                        if (chessBoard[x][y] == 2) {
                            g2d.setColor(Color.BLACK);
                            g2d.drawOval(px, py, 30, 30);
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public void onLoginSuccess(User user) {}
    
    @Override
    public void onLoginFailed(String message) {}
    
    @Override
    public void onDisconnect() {
        SwingInvoke.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, "与服务器断开连接", "错误", JOptionPane.ERROR_MESSAGE);
        });
    }
    
    @Override
    public void onUserListUpdate(List<UserDto> users) {}
    
    @Override
    public void onRoomListUpdate(List<RoomDto> rooms) {}
    
    @Override
    public void onRoomUpdate(RoomDto room) {
        if (room.getId() != this.roomId) return;
        
        SwingInvoke.invokeLater(() -> {
            if (room.getLeftPlayer() != null) {
                leftPlayer = room.getLeftPlayer();
                leftPlayerLabel.setText(room.getLeftPlayer().getName());
            }
            if (room.getRightPlayer() != null) {
                rightPlayer = room.getRightPlayer();
                rightPlayerLabel.setText(room.getRightPlayer().getName());
            }
            watchers = room.getWatchers();
            watcherCountLabel.setText("观战者: " + room.getWatcherCount() + "人");
        });
    }
    
    @Override
    public void onWatchEnter(RoomDto room) {}
    
    @Override
    public void onWatcherListUpdate(WatcherListDto watchers) {
        SwingInvoke.invokeLater(() -> {
            this.watchers = watchers.getWatchers();
            watcherCountLabel.setText("观战者: " + (watchers.getWatchers() != null ? watchers.getWatchers().size() : 0) + "人");
        });
    }
    
    @Override
    public void onGameReady(GameReadyDto ready) {
        log.info("收到准备状态更新: roomId={}, isLeft={}, ready={}", 
                ready.getRoomId(), ready.isLeft(), ready.isReady());
    }
    
    @Override
    public void onGameStart() {
        SwingInvoke.invokeLater(() -> {
            gameStarted = true;
            canPlay = isLeft;
            
            if (regretBtn != null) regretBtn.setEnabled(true);
            if (surrenderBtn != null) surrenderBtn.setEnabled(true);
            
            JOptionPane.showMessageDialog(this, "游戏开始！" + (isLeft ? "你执黑棋先行" : "你执白棋后行"));
        });
    }
    
    @Override
    public void onGameMove(GameMoveDto move) {
        if (move.getRoomId() != this.roomId) return;
        
        SwingInvoke.invokeLater(() -> {
            if (move.getChess() != null) {
                chessBoard = move.getChess();
            } else if (move.getX() >= 0 && move.getY() >= 0) {
                int color = move.isLeft() ? 1 : 2;
                chessBoard[move.getX()][move.getY()] = color;
            }
            
            chessPanel.repaint();
            moveCount++;
            
            if (!isWatcher) {
                canPlay = move.isLeft() != isLeft;
            }
        });
    }
    
    @Override
    public void onGameOver(GameOverDto over) {
        if (over.getRoomId() != this.roomId) return;
        
        SwingInvoke.invokeLater(() -> {
            gameStarted = false;
            canPlay = false;
            
            boolean iWon = (isLeft && over.isLeftWinner()) || (!isLeft && !over.isLeftWinner());
            
            String message = iWon ? "恭喜你获胜！" : "你输了，再接再厉！";
            String title = iWon ? "胜利" : "失败";
            
            JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
            resetGame();
        });
    }
    
    @Override
    public void onRegretRequest(RegretRequest request) {
        SwingInvoke.invokeLater(() -> {
            int result = JOptionPane.showConfirmDialog(this,
                    "对方请求悔棋，是否同意？", "悔棋请求",
                    JOptionPane.YES_NO_OPTION);
            
            if (client != null) {
                client.sendRegretResponse(request.getRoomId(), request.isLeft(), result == JOptionPane.YES_OPTION);
            }
        });
    }
    
    @Override
    public void onRegretResponse(RegretResponse response) {
        SwingInvoke.invokeLater(() -> {
            if (response.isAgreed()) {
                JOptionPane.showMessageDialog(this, "对方同意悔棋！", "悔棋成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "对方拒绝悔棋！", "悔棋失败", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    @Override
    public void onRoomChat(ChatMessageDto chat) {
        SwingInvoke.invokeLater(() -> {
            String text = chatArea.getText();
            chatArea.setText(text + chat.getSender() + ": " + chat.getContent() + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    
    @Override
    public void onPublicChat(ChatMessageDto chat) {}
}
