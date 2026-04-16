package com.game.client.ui;

import com.game.client.core.GameWebSocketClient;
import com.game.client.core.SwingInvoke;
import com.game.common.dto.*;
import com.game.common.entity.User;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

@Slf4j
public class HomeFrame extends JFrame implements GameCallback {
    
    private User currentUser;
    private GameWebSocketClient client;
    
    private JButton netButton = new JButton("联网对战");
    private JButton robotButton = new JButton("人机对战");
    private JButton userButton = new JButton();
    private JButton logoffButton = new JButton("退出");
    
    private JPanel contentPane = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            Image image = new ImageIcon("resource/imag/home.png").getImage();
            g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
        }
    };
    
    public HomeFrame() {
        client = GameWebSocketClient.getInstance();
        client.setCallback(this);
        
        if (!client.isConnected()) {
            client.connect();
        }
        
        initUI();
    }
    
    private void initUI() {
        setTitle("五子棋");
        setSize(1000, 562);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon("resource/imag/logo.png").getImage());
        setLocationRelativeTo(null);
        
        contentPane.setLayout(null);
        
        int btnWidth = getWidth() / 6;
        int btnHeight = getHeight() / 14;
        int startY = (int) (getHeight() * 0.5);
        int startX = (int) (getWidth() * 0.2);
        
        netButton.setBounds(startX, startY, btnWidth, btnHeight);
        netButton.setFocusPainted(false);
        netButton.setFont(new Font("宋体", Font.BOLD, 14));
        
        robotButton.setBounds(startX, startY + btnHeight + 20, btnWidth, btnHeight);
        robotButton.setFocusPainted(false);
        robotButton.setFont(new Font("宋体", Font.BOLD, 14));
        
        userButton.setBounds(startX, startY, btnWidth, btnHeight);
        userButton.setFocusPainted(false);
        userButton.setFont(new Font("宋体", Font.BOLD, 14));
        userButton.setVisible(false);
        
        logoffButton.setBounds(startX, startY + btnHeight + 20, btnWidth, btnHeight);
        logoffButton.setFocusPainted(false);
        logoffButton.setFont(new Font("宋体", Font.BOLD, 14));
        logoffButton.setVisible(false);
        
        addActionListeners();
        
        contentPane.add(netButton);
        contentPane.add(robotButton);
        add(contentPane);
        
        setVisible(true);
    }
    
    private void addActionListeners() {
        netButton.addActionListener(e -> {
            String username = JOptionPane.showInputDialog(this, "请输入用户名:", "登录", JOptionPane.PLAIN_MESSAGE);
            if (username != null && !username.trim().isEmpty()) {
                if (!client.isConnected()) {
                    client.reconnect();
                }
                client.login(username.trim());
            }
        });
        
        robotButton.addActionListener(e -> {
            new GameRoomFrame(this, null, null, true);
            setVisible(false);
        });
        
        userButton.addActionListener(e -> {
            new RoomListFrame(this, currentUser);
            setVisible(false);
        });
        
        logoffButton.addActionListener(e -> {
            client.logout();
            contentPane.remove(userButton);
            contentPane.remove(logoffButton);
            contentPane.add(netButton);
            contentPane.add(robotButton);
            netButton.setVisible(true);
            robotButton.setVisible(true);
            userButton.setVisible(false);
            logoffButton.setVisible(false);
            currentUser = null;
            contentPane.repaint();
        });
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (client.isConnected()) {
                    client.close();
                }
            }
        });
    }
    
    @Override
    public void onLoginSuccess(User user) {
        SwingInvoke.invokeLater(() -> {
            this.currentUser = user;
            userButton.setText(user.getName());
            
            contentPane.remove(netButton);
            contentPane.remove(robotButton);
            contentPane.add(userButton);
            contentPane.add(logoffButton);
            
            netButton.setVisible(false);
            robotButton.setVisible(false);
            userButton.setVisible(true);
            logoffButton.setVisible(true);
            
            contentPane.repaint();
            JOptionPane.showMessageDialog(this, "登录成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            
            new RoomListFrame(this, user);
            setVisible(false);
        });
    }
    
    @Override
    public void onLoginFailed(String message) {
        SwingInvoke.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "登录失败", JOptionPane.ERROR_MESSAGE);
        });
    }
    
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
    public void onRoomUpdate(RoomDto room) {}
    
    @Override
    public void onWatchEnter(RoomDto room) {}
    
    @Override
    public void onWatcherListUpdate(WatcherListDto watchers) {}
    
    @Override
    public void onGameReady(GameReadyDto ready) {}
    
    @Override
    public void onGameStart() {}
    
    @Override
    public void onGameMove(GameMoveDto move) {}
    
    @Override
    public void onGameOver(GameOverDto over) {}
    
    @Override
    public void onRegretRequest(RegretRequest request) {}
    
    @Override
    public void onRegretResponse(RegretResponse response) {}
    
    @Override
    public void onRoomChat(ChatMessageDto chat) {}
    
    @Override
    public void onPublicChat(ChatMessageDto chat) {}
}
