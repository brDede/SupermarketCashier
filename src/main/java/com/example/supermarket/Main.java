package com.example.supermarket;

import com.example.supermarket.ui.MainFrame;
import javax.swing.*;

/**
 * 超市收银系统 - 主类
 * 作用：程序入口点，启动应用程序
 */
public class Main {
    public static void main(String[] args) {
        // 使用SwingUtilities.invokeLater确保线程安全
        SwingUtilities.invokeLater(() -> {
            try {
                // 设置系统外观（可选）
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                // 创建并显示主窗口
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);

                System.out.println("超市收银系统已启动");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "程序启动失败: " + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}