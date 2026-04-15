package com.game.client.ui;

import com.game.client.core.GameWebSocketClient;
import com.game.client.core.SwingInvoke;
import com.game.common.constant.RoomStatus;
import com.game.common.dto.*;
import com.game.common.entity.User;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

@Slf4j
public class RoomListFrame extends JFrame implements GameCallback {
    
    private final HomeFrame homeFrame;
    private final User currentUser;
    private final GameWebSocketClient client;
    
    private JPanel roomsPanel;
    private JTextArea chatArea;
    private JTextField chatInput;
    private JList<UserDto> userList;
    private DefaultListModel<UserDto> userListModel;
    
    private List<RoomDto> rooms;
    
    public RoomListFrame(HomeFrame homeFrame, User user) {
        this.homeFrame = homeFrame;
        this.currentUser = user;
        this.client = GameWebSocketClient.getInstance();
        this.client.setCallback(this);
        this.rooms = client.getRooms();
        
        initUI();
    }
    
    private void initUI() {
        setTitle("五子棋 - 大厅");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon("resource/imag/logo.png").getImage());
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Image image = new ImageIcon("resource/imag/ting.png").getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        mainPanel.setLayout(null);
        add(mainPanel);
        
        JPanel userInfoPanel = createUserInfoPanel();
        userInfoPanel.setBounds(20, 20, 200, 150);
        mainPanel.add(userInfoPanel);
        
        JPanel leftPanel = createLeftPanel();
        leftPanel.setBounds(20, 180, 200, 450);
        mainPanel.add(leftPanel);
        
        JPanel centerPanel = createCenterPanel();
        centerPanel.setBounds(250, 80, 500, 550);
        mainPanel.add(centerPanel);
        
        JPanel rightPanel = createRightPanel();
        rightPanel.setBounds(770, 80, 200, 550);
        mainPanel.add(rightPanel);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                client.logout();
            }
        });
        
        setVisible(true);
        refreshRoomList();
    }
    
    private JPanel createUserInfoPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(null);
        
        JLabel avatarLabel = new JLabel();
        avatarLabel.setIcon(new ImageIcon(currentUser.getFileName()));
        avatarLabel.setBounds(10, 10, 60, 60);
        panel.add(avatarLabel);
        
        JLabel nameLabel = new JLabel(currentUser.getName());
        nameLabel.setBounds(80, 20, 100, 30);
        nameLabel.setFont(new Font("宋体", Font.BOLD, 16));
        panel.add(nameLabel);
        
        JLabel winLabel = new JLabel("胜: " + currentUser.getWinNum());
        winLabel.setBounds(10, 80, 60, 25);
        panel.add(winLabel);
        
        JLabel loseLabel = new JLabel("败: " + currentUser.getLoseNum());
        loseLabel.setBounds(80, 80, 60, 25);
        panel.add(loseLabel);
        
        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setBounds(10, 115, 180, 30);
        logoutBtn.addActionListener(e -> {
            client.logout();
            homeFrame.setVisible(true);
            dispose();
        });
        panel.add(logoutBtn);
        
        return panel;
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("在线用户");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);
        
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof UserDto) {
                    setText(((UserDto) value).getName());
                }
                return this;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        refreshUserList();
        
        return panel;
    }
    
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("房间列表");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("宋体", Font.BOLD, 16));
        panel.add(title, BorderLayout.NORTH);
        
        roomsPanel = new JPanel();
        roomsPanel.setOpaque(false);
        roomsPanel.setLayout(new GridLayout(6, 2, 15, 15));
        
        JScrollPane scrollPane = new JScrollPane(roomsPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("大厅聊天");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("宋体", Font.BOLD, 14));
        panel.add(title, BorderLayout.NORTH);
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setOpaque(false);
        chatArea.setLineWrap(true);
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setOpaque(false);
        
        chatInput = new JTextField();
        chatInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendPublicChat();
                }
            }
        });
        inputPanel.add(chatInput, BorderLayout.CENTER);
        
        JButton sendBtn = new JButton("发送");
        sendBtn.addActionListener(e -> sendPublicChat());
        inputPanel.add(sendBtn, BorderLayout.EAST);
        
        panel.add(inputPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void sendPublicChat() {
        String content = chatInput.getText().trim();
        if (!content.isEmpty()) {
            client.sendPublicChat(currentUser.getName(), content);
            chatInput.setText("");
        }
    }
    
    private void refreshRoomList() {
        roomsPanel.removeAll();
        
        for (int i = 0; i < 12; i++) {
            RoomDto room = findRoomById(i);
            if (room == null) {
                room = RoomDto.builder()
                        .id(i)
                        .status(RoomStatus.IDLE)
                        .watcherCount(0)
                        .build();
            }
            
            JPanel roomPanel = createRoomPanel(room);
            roomsPanel.add(roomPanel);
        }
        
        roomsPanel.revalidate();
        roomsPanel.repaint();
    }
    
    private RoomDto findRoomById(int id) {
        if (rooms == null) return null;
        for (RoomDto room : rooms) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }
    
    private JPanel createRoomPanel(RoomDto room) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        
        JButton leftBtn = new JButton();
        leftBtn.setPreferredSize(new Dimension(45, 45));
        if (room.getLeftPlayer() != null) {
            ImageIcon icon = new ImageIcon(room.getLeftPlayer().getFileName());
            leftBtn.setIcon(new ImageIcon(icon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH)));
        } else {
            leftBtn.setIcon(new ImageIcon("resource/imag/kong.png"));
        }
        
        int roomId = room.getId();
        leftBtn.addActionListener(e -> {
            if (room.getLeftPlayer() == null) {
                client.enterRoom(roomId, true);
                openGameRoom(roomId, true, false);
            }
        });
        panel.add(leftBtn);
        
        JLabel tableLabel = new JLabel();
        ImageIcon tableIcon = new ImageIcon("resource/imag/table.png");
        tableLabel.setIcon(new ImageIcon(tableIcon.getImage().getScaledInstance(80, 80, Image.SCALE_DEFAULT)));
        panel.add(tableLabel);
        
        JButton rightBtn = new JButton();
        rightBtn.setPreferredSize(new Dimension(45, 45));
        if (room.getRightPlayer() != null) {
            ImageIcon icon = new ImageIcon(room.getRightPlayer().getFileName());
            rightBtn.setIcon(new ImageIcon(icon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH)));
        } else {
            rightBtn.setIcon(new ImageIcon("resource/imag/kong.png"));
        }
        rightBtn.addActionListener(e -> {
            if (room.getRightPlayer() == null) {
                client.enterRoom(roomId, false);
                openGameRoom(roomId, false, false);
            }
        });
        panel.add(rightBtn);
        
        if (room.getStatus() != RoomStatus.IDLE) {
            JButton watchBtn = new JButton("观战");
            watchBtn.setPreferredSize(new Dimension(60, 25));
            watchBtn.addActionListener(e -> {
                client.enterWatch(roomId);
            });
            panel.add(watchBtn);
        }
        
        if (room.getWatcherCount() > 0) {
            JLabel watcherLabel = new JLabel("(" + room.getWatcherCount() + "人观战)");
            watcherLabel.setForeground(Color.RED);
            watcherLabel.setFont(new Font("宋体", Font.PLAIN, 10));
            panel.add(watcherLabel);
        }
        
        JLabel roomIdLabel = new JLabel("房间" + (roomId + 1));
        roomIdLabel.setFont(new Font("宋体", Font.BOLD, 12));
        panel.add(roomIdLabel);
        
        return panel;
    }
    
    private void openGameRoom(int roomId, boolean isLeft, boolean isWatcher) {
        new GameRoomFrame(this, roomId, isLeft, isWatcher, currentUser);
        setVisible(false);
    }
    
    private void refreshUserList() {
        userListModel.clear();
        List<UserDto> users = client.getOnlineUsers();
        if (users != null) {
            for (UserDto user : users) {
                userListModel.addElement(user);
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
    public void onUserListUpdate(List<UserDto> users) {
        SwingInvoke.invokeLater(this::refreshUserList);
    }
    
    @Override
    public void onRoomListUpdate(List<RoomDto> rooms) {
        SwingInvoke.invokeLater(() -> {
            this.rooms = rooms;
            refreshRoomList();
        });
    }
    
    @Override
    public void onRoomUpdate(RoomDto room) {
        SwingInvoke.invokeLater(() -> {
            if (rooms != null) {
                for (int i = 0; i < rooms.size(); i++) {
                    if (rooms.get(i).getId() == room.getId()) {
                        rooms.set(i, room);
                        break;
                    }
                }
            }
            refreshRoomList();
        });
    }
    
    @Override
    public void onWatchEnter(RoomDto room) {
        SwingInvoke.invokeLater(() -> {
            openGameRoom(room.getId(), false, true);
        });
    }
    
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
    public void onPublicChat(ChatMessageDto chat) {
        SwingInvoke.invokeLater(() -> {
            String text = chatArea.getText();
            chatArea.setText(text + chat.getSender() + ": " + chat.getContent() + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
}
