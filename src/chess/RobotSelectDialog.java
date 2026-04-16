package chess;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import util.ai.Difficulty;

public class RobotSelectDialog extends JDialog {
    
    private Difficulty selectedDifficulty = null;
    private boolean confirmed = false;
    
    public RobotSelectDialog(JFrame parent) {
        super(parent, "选择机器人对手", true);
        initUI();
        setLocationRelativeTo(parent);
    }
    
    private void initUI() {
        setSize(500, 400);
        setResizable(false);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("选择机器人难度");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        
        mainPanel.add(Box.createVerticalStrut(20));
        
        JPanel difficultyPanel = new JPanel(new GridLayout(4, 1, 10, 15));
        difficultyPanel.setBorder(BorderFactory.createTitledBorder("难度等级"));
        
        ButtonGroup group = new ButtonGroup();
        
        JRadioButton easyBtn = createDifficultyButton(Difficulty.EASY, 
            "初级机器人 - 适合新手入门", 
            "机器人会偶尔犯错，思考时间较短");
        JRadioButton mediumBtn = createDifficultyButton(Difficulty.MEDIUM,
            "中级机器人 - 有一定基础",
            "机器人会进行基本的攻防策略");
        JRadioButton hardBtn = createDifficultyButton(Difficulty.HARD,
            "高级机器人 - 需要技巧",
            "机器人使用深度搜索，攻防兼备");
        JRadioButton proBtn = createDifficultyButton(Difficulty.PROFESSIONAL,
            "专业机器人 - 高手挑战",
            "机器人使用高级AI算法，难以击败");
        
        group.add(easyBtn);
        group.add(mediumBtn);
        group.add(hardBtn);
        group.add(proBtn);
        
        easyBtn.addActionListener(e -> selectedDifficulty = Difficulty.EASY);
        mediumBtn.addActionListener(e -> selectedDifficulty = Difficulty.MEDIUM);
        hardBtn.addActionListener(e -> selectedDifficulty = Difficulty.HARD);
        proBtn.addActionListener(e -> selectedDifficulty = Difficulty.PROFESSIONAL);
        
        difficultyPanel.add(easyBtn);
        difficultyPanel.add(mediumBtn);
        difficultyPanel.add(hardBtn);
        difficultyPanel.add(proBtn);
        
        mainPanel.add(difficultyPanel);
        
        mainPanel.add(Box.createVerticalStrut(20));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        
        JButton startBtn = new JButton("开始对战");
        startBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        startBtn.setPreferredSize(new Dimension(120, 40));
        startBtn.addActionListener(e -> {
            if (selectedDifficulty == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个难度等级！",
                    "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            confirmed = true;
            dispose();
        });
        
        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.addActionListener(e -> {
            confirmed = false;
            dispose();
        });
        
        buttonPanel.add(startBtn);
        buttonPanel.add(cancelBtn);
        
        mainPanel.add(buttonPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        setIconImage(new ImageIcon("resource/imag/logo.png").getImage());
    }
    
    private JRadioButton createDifficultyButton(Difficulty difficulty, String title, String description) {
        JRadioButton btn = new JRadioButton();
        btn.setLayout(new BorderLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        
        contentPanel.add(titleLabel);
        contentPanel.add(descLabel);
        
        btn.add(contentPanel, BorderLayout.CENTER);
        
        return btn;
    }
    
    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public static Difficulty showDialog(JFrame parent) {
        RobotSelectDialog dialog = new RobotSelectDialog(parent);
        dialog.setVisible(true);
        return dialog.isConfirmed() ? dialog.getSelectedDifficulty() : null;
    }
}
