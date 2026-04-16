package chess;

import util.game.GameType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameSelectDialog extends JDialog {
    
    private GameType selectedGame = null;
    private boolean confirmed = false;
    
    public GameSelectDialog(JFrame parent) {
        super(parent, "选择游戏", true);
        initUI();
        setLocationRelativeTo(parent);
    }
    
    private void initUI() {
        setSize(500, 350);
        setResizable(false);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("请选择您想玩的游戏");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        
        mainPanel.add(Box.createVerticalStrut(40));
        
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton fiveButton = createGameButton(GameType.FIVE_IN_A_ROW, 
            "resource/imag/logo.png", "经典五子棋\n15路棋盘\n五子连珠获胜");
        JButton goButton = createGameButton(GameType.GO, 
            "resource/imag/white.png", "围棋\n19路棋盘\n占地为王");
        
        fiveButton.addActionListener(e -> {
            selectedGame = GameType.FIVE_IN_A_ROW;
            confirmed = true;
            dispose();
        });
        
        goButton.addActionListener(e -> {
            selectedGame = GameType.GO;
            confirmed = true;
            dispose();
        });
        
        buttonPanel.add(fiveButton);
        buttonPanel.add(goButton);
        
        mainPanel.add(buttonPanel);
        
        mainPanel.add(Box.createVerticalStrut(30));
        
        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(100, 35));
        cancelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelButton.addActionListener(e -> {
            confirmed = false;
            dispose();
        });
        mainPanel.add(cancelButton);
        
        add(mainPanel, BorderLayout.CENTER);
        
        setIconImage(new ImageIcon("resource/imag/logo.png").getImage());
    }
    
    private JButton createGameButton(GameType gameType, String iconPath, String description) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout(10, 10));
        button.setPreferredSize(new Dimension(180, 180));
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        
        JLabel iconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(iconPath);
            Image scaledImage = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            iconLabel.setText("🎮");
            iconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 60));
        }
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel nameLabel = new JLabel(gameType.getName());
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JTextArea descArea = new JTextArea(description);
        descArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        descArea.setForeground(Color.GRAY);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(nameLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(descArea);
        
        button.add(iconLabel, BorderLayout.CENTER);
        button.add(textPanel, BorderLayout.SOUTH);
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 2));
                button.setBackground(new Color(240, 248, 255));
            }
            public void mouseExited(MouseEvent e) {
                button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }
    
    public GameType getSelectedGame() {
        return selectedGame;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public static GameType showDialog(JFrame parent) {
        GameSelectDialog dialog = new GameSelectDialog(parent);
        dialog.setVisible(true);
        return dialog.isConfirmed() ? dialog.getSelectedGame() : null;
    }
}
