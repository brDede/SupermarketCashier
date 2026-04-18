package com.example.supermarket.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * 登录窗口类
 * 作用：用户登录界面，验证用户名和密码
 */
public class LoginFrame extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(LoginFrame.class);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;

    // 登录成功回调
    private LoginCallback loginCallback;

    public LoginFrame() {
        initializeUI();
        logger.info("登录窗口初始化完成");
    }

    /**
     * 初始化用户界面
     */
    private void initializeUI() {
        setTitle("超市收银系统 - 登录");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // 标题标签
        JLabel titleLabel = new JLabel("超市收银系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 123, 255));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 15));

        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        usernameField = new JTextField(15);
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JLabel passwordLabel = new JLabel("密码:");
        passwordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordField.setEchoChar('●');

        inputPanel.add(usernameLabel);
        inputPanel.add(usernameField);
        inputPanel.add(passwordLabel);
        inputPanel.add(passwordField);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        loginButton = new JButton("登录");
        loginButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(100, 35));
        loginButton.setBackground(new Color(0, 123, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(100, 35));

        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 绑定事件
        bindEvents();

        // 默认焦点在用户名输入框
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
    }

    /**
     * 绑定事件监听器
     */
    private void bindEvents() {
        // 登录按钮点击事件
        loginButton.addActionListener(e -> performLogin());

        // 取消按钮点击事件
        cancelButton.addActionListener(e -> {
            logger.info("用户取消登录");
            System.exit(0);
        });

        // 密码框回车事件
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });

        // 用户名框回车事件
        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    passwordField.requestFocusInWindow();
                }
            }
        });
    }

    /**
     * 执行登录验证
     */
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // 输入验证
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "请输入用户名", "输入错误",
                    JOptionPane.WARNING_MESSAGE);
            usernameField.requestFocusInWindow();
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "请输入密码", "输入错误",
                    JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocusInWindow();
            return;
        }

        // 验证用户名和密码（简化版本，实际应从数据库验证）
        if (validateUser(username, password)) {
            logger.info("用户登录成功: {}", username);

            if (loginCallback != null) {
                loginCallback.onLoginSuccess(username);
            }

            dispose();  // 关闭登录窗口

            // 打开主窗口
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(username);
                mainFrame.setVisible(true);
            });

        } else {
            logger.warn("用户登录失败: {}", username);
            JOptionPane.showMessageDialog(this,
                    "用户名或密码错误", "登录失败",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    /**
     * 验证用户（简化实现）
     * 实际应用中应该从数据库验证
     *
     * @param username 用户名
     * @param password 密码
     * @return boolean 是否验证通过
     */
    private boolean validateUser(String username, String password) {
        // 简化验证：默认用户名 admin，密码 123456
        // 也可以添加其他测试账号
        return ("admin".equals(username) && "123456".equals(password)) ||
                ("cashier".equals(username) && "123456".equals(password));
    }

    /**
     * 设置登录成功回调
     *
     * @param callback 回调接口
     */
    public void setLoginCallback(LoginCallback callback) {
        this.loginCallback = callback;
    }

    /**
     * 登录回调接口
     */
    public interface LoginCallback {
        void onLoginSuccess(String username);
    }

    /**
     * 主方法 - 用于单独测试登录窗口
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
