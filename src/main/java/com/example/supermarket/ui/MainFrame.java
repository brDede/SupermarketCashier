package com.example.supermarket.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

/**
 * 主窗口类
 * 作用：应用程序的主界面，包含菜单栏和各个功能面板
 */
public class MainFrame extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(MainFrame.class);

    // 面板实例
    private CashierPanel cashierPanel;
    private ProductManagementPanel productManagementPanel;

    // 当前登录用户
    private String currentUser;

    public MainFrame() {
        this("ADMIN");
    }

    public MainFrame(String username) {
        this.currentUser = username;
        initializeUI();
        logger.info("主窗口初始化完成，当前用户: {}", username);
    }

    /**
     * 初始化用户界面
     */
    private void initializeUI() {
        // 设置系统默认外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.error("设置系统外观失败", e);
        }

        // 设置窗口基本属性
        setTitle("超市收银系统 - 当前用户: " + currentUser);
        setSize(1200, 800);
        setLocationRelativeTo(null);  // 居中显示
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建菜单栏
        createMenuBar();

        // 创建标签页面板
        JTabbedPane tabbedPane = new JTabbedPane();

        // 创建各个功能面板
        cashierPanel = new CashierPanel();
        productManagementPanel = new ProductManagementPanel();

        // 添加标签页
        tabbedPane.addTab("收银台", new ImageIcon(), cashierPanel, "商品收银结账");
        tabbedPane.addTab("商品管理", new ImageIcon(), productManagementPanel, "商品信息维护");

        // 将标签页添加到窗口
        add(tabbedPane, BorderLayout.CENTER);

        // 创建状态栏
        createStatusBar();

        logger.info("主界面初始化完成");
    }

    /**
     * 创建菜单栏
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // 系统菜单
        JMenu systemMenu = new JMenu("系统");
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this,
                    "确定要退出系统吗？", "确认退出",
                    JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                logger.info("用户退出系统");
                System.exit(0);
            }
        });
        systemMenu.add(exitItem);

        // 帮助菜单
        JMenu helpMenu = new JMenu("帮助");
        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(systemMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * 创建状态栏
     */
    private void createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());

        JLabel statusLabel = new JLabel("  就绪");
        JLabel timeLabel = new JLabel(java.time.LocalDateTime.now().toString() + "  ");

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(timeLabel, BorderLayout.EAST);

        add(statusBar, BorderLayout.SOUTH);

        // 启动时间更新线程
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    SwingUtilities.invokeLater(() ->
                            timeLabel.setText(java.time.LocalDateTime.now().toString() + "  "));
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }

    /**
     * 显示关于对话框
     */
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "超市收银系统 v1.0\n\n" +
                        "功能：\n" +
                        "  • 商品收银结账\n" +
                        "  • 商品信息管理\n" +
                        "  • 销售报表统计\n\n" +
                        "© 2024 SupermarketCashier",
                "关于",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 设置当前用户
     *
     * @param username 用户名
     */
    public void setCurrentUser(String username) {
        this.currentUser = username;
        setTitle("超市收银系统 - 当前用户: " + currentUser);
    }
}
