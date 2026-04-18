package com.example.supermarket;

import com.example.supermarket.dao.DatabaseConnection;
import javax.swing.JOptionPane;

public class DatabaseTest {
    public static void main(String[] args) {
        System.out.println("开始测试数据库连接...");

        if (DatabaseConnection.testConnection()) {
            JOptionPane.showMessageDialog(
                    null,
                    "✅ 数据库连接成功！",
                    "连接测试",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    null,
                    "❌ 数据库连接失败，请检查：\n" +
                            "1. MySQL服务是否启动\n" +
                            "2. 数据库配置是否正确\n" +
                            "3. 网络连接是否正常",
                    "连接测试",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}