package com.game.client;

import com.formdev.flatlaf.FlatLightLaf;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;

@Slf4j
public class GameClientApplication {
    
    public static void main(String[] args) {
        FlatLightLaf.setup();
        
        UIManager.put("CheckBox.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Tree.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Viewport.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("ProgressBar.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("RadioButtonMenuItem.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("FormattedTextField.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("ToolBar.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("ColorChooser.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("ToggleButton.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Panel.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("TextArea.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Menu.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("RadioButtonMenuItem.acceleratorFont", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Spinner.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Menu.acceleratorFont", new java.awt.Font("宋体", 0, 14));
        UIManager.put("CheckBoxMenuItem.acceleratorFont", new java.awt.Font("宋体", 0, 14));
        UIManager.put("TableHeader.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("TextField.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("OptionPane.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("MenuBar.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Button.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Label.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("PasswordField.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("InternalFrame.titleFont", new java.awt.Font("宋体", 0, 14));
        UIManager.put("OptionPane.buttonFont", new java.awt.Font("宋体", 0, 14));
        UIManager.put("ScrollPane.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("MenuItem.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("ToolTip.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("List.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("OptionPane.messageFont", new java.awt.Font("宋体", 0, 14));
        UIManager.put("EditorPane.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("Table.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("TabbedPane.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("RadioButton.font", new java.awt.Font("宋体", 0, 14));
        UIManager.put("CheckBoxMenuItem.font", new java.awt.Font("宋体", 0, 14));
        
        SwingUtilities.invokeLater(() -> {
            new com.game.client.ui.HomeFrame();
        });
    }
}
