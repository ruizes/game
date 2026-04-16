package chess;

import util.game.GoGame;
import util.AudioPlayer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GoRoom extends JFrame {
    
    private Home home;
    private GoPanel goPanel;
    private JLabel currentPlayerLabel;
    private JLabel blackCapturesLabel;
    private JLabel whiteCapturesLabel;
    private JLabel statusLabel;
    private boolean isAI = true;
    
    public GoRoom(Home home) {
        this.home = home;
        this.isAI = true;
        initUI();
    }
    
    public GoRoom(Home home, boolean isAI) {
        this.home = home;
        this.isAI = isAI;
        initUI();
    }
    
    private void initUI() {
        setTitle("围棋 - 人机对战");
        setSize(900, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setIconImage(new ImageIcon("resource/imag/logo.png").getImage());
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("游戏信息"));
        
        currentPlayerLabel = new JLabel("当前: 黑棋落子");
        currentPlayerLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        currentPlayerLabel.setForeground(new Color(100, 50, 0));
        
        blackCapturesLabel = new JLabel("黑方提子: 0");
        blackCapturesLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        whiteCapturesLabel = new JLabel("白方提子: 0");
        whiteCapturesLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        statusLabel = new JLabel("");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        statusLabel.setForeground(Color.BLUE);
        
        topPanel.add(currentPlayerLabel);
        topPanel.add(blackCapturesLabel);
        topPanel.add(whiteCapturesLabel);
        topPanel.add(statusLabel);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("棋盘"));
        
        goPanel = new GoPanel(this, isAI);
        JScrollPane scrollPane = new JScrollPane(goPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createTitledBorder("游戏规则"));
        rightPanel.setPreferredSize(new Dimension(180, 0));
        
        JTextArea ruleText = new JTextArea();
        ruleText.setEditable(false);
        ruleText.setLineWrap(true);
        ruleText.setWrapStyleWord(true);
        ruleText.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        ruleText.setText("围棋规则：\n\n" +
                        "1. 黑棋先行，双方轮流落子\n" +
                        "2. 棋子落在棋盘交叉点上\n" +
                        "3. 棋子无气时被提走\n" +
                        "4. 禁止全局同形（打劫）\n" +
                        "5. 双方连续弃权游戏结束\n" +
                        "6. 黑方贴6.5目\n\n" +
                        "操作说明：\n" +
                        "• 点击棋盘交叉点落子\n" +
                        "• 弃权按钮：放弃当前回合\n" +
                        "• 悔棋按钮：撤销上一步\n" +
                        "• 重新开始：重置游戏");
        
        rightPanel.add(ruleText);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        JButton passButton = new JButton("弃权 (Pass)");
        passButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passButton.addActionListener(e -> goPanel.pass());
        
        JButton undoButton = new JButton("悔棋");
        undoButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        undoButton.addActionListener(e -> goPanel.undo());
        
        JButton restartButton = new JButton("重新开始");
        restartButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        restartButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, 
                "确定要重新开始吗？", "确认", 
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                goPanel.resetGame();
                updateStatus();
            }
        });
        
        JButton exitButton = new JButton("返回主菜单");
        exitButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        exitButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, 
                "确定要返回主菜单吗？", "确认", 
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                toHome();
            }
        });
        
        buttonPanel.add(passButton);
        buttonPanel.add(undoButton);
        buttonPanel.add(restartButton);
        buttonPanel.add(exitButton);
        
        rightPanel.add(buttonPanel);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.EAST);
        
        add(mainPanel);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                toHome();
            }
        });
        
        setVisible(true);
        updateStatus();
    }
    
    public void updateStatus() {
        GoGame game = goPanel.getGame();
        int currentPlayer = game.getCurrentPlayer();
        
        currentPlayerLabel.setText("当前: " + (currentPlayer == GoGame.BLACK ? "黑棋" : "白棋") + "落子");
        currentPlayerLabel.setForeground(currentPlayer == GoGame.BLACK ? new Color(100, 50, 0) : Color.GRAY);
        
        blackCapturesLabel.setText("黑方提子: " + game.getBlackCaptures());
        whiteCapturesLabel.setText("白方提子: " + game.getWhiteCaptures());
        
        if (goPanel.isThinking()) {
            statusLabel.setText("AI思考中...");
        } else if (game.isGameOver()) {
            statusLabel.setText("游戏结束");
        } else {
            statusLabel.setText("");
        }
    }
    
    private void toHome() {
        this.dispose();
        if (home != null) {
            home.setVisible(true);
        } else {
            new Home();
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            new GoRoom(null, true);
        });
    }
}
