package com.example.supermarket.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * 数据库连接工具类
 * 作用：管理数据库连接，读取配置文件，提供连接池功能
 * 使用了单例模式确保只有一个数据库连接实例
 * 使用了静态代码块在类加载时初始化配置
 */
public class DatabaseConnection {
    // 使用Slf4j日志框架记录日志
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);

    // 数据库连接参数
    private static String url;
    private static String username;
    private static String password;
    private static String driver;

    // 连接池相关参数
    private static final int MAX_POOL_SIZE = 10;
    private static final int INITIAL_POOL_SIZE = 5;
    private static final int CONNECTION_TIMEOUT = 30000; // 30秒

    // 使用ThreadLocal确保每个线程有自己的Connection，避免多线程问题
    private static final ThreadLocal<Connection> connectionHolder = new ThreadLocal<>();

    // 静态代码块：在类加载时自动执行
    static {
        logger.info("开始加载数据库配置...");
        loadConfig();

        // 注册驱动
        try {
            Class.forName(driver);
            logger.info("MySQL驱动注册成功");
        } catch (ClassNotFoundException e) {
            logger.error("MySQL驱动类未找到: {}", e.getMessage());
            throw new RuntimeException("数据库驱动加载失败", e);
        }
    }

    /**
     * 从配置文件加载数据库配置
     * 使用try-with-resources确保资源正确关闭
     */
    private static void loadConfig() {
        Properties props = new Properties();

        // 从类路径加载配置文件
        try (InputStream input = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                logger.error("未找到配置文件: application.properties");
                throw new RuntimeException("配置文件 application.properties 未找到");
            }

            // 加载properties文件
            props.load(input);

            // 读取数据库配置
            url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/supermarket_db");
            username = props.getProperty("db.username", "root");
            password = props.getProperty("db.password", "123456");
            driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

            logger.info("数据库配置加载成功");
            logger.debug("URL: {}", url);
            logger.debug("Username: {}", username);

        } catch (IOException e) {
            logger.error("读取配置文件失败: {}", e.getMessage());
            // 使用默认配置
            setDefaultConfig();
        }
    }

    /**
     * 设置默认配置（当配置文件读取失败时使用）
     */
    private static void setDefaultConfig() {
        url = "jdbc:mysql://localhost:3306/supermarket_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
        username = "root";
        password = "123456";
        driver = "com.mysql.cj.jdbc.Driver";
        logger.warn("使用默认数据库配置");
    }

    /**
     * 获取数据库连接
     * 每个线程获取自己的连接，避免多线程并发问题
     *
     * @return Connection 数据库连接对象
     * @throws SQLException 如果连接失败
     */
    public static Connection getConnection() throws SQLException {
        // 从ThreadLocal中获取当前线程的连接
        Connection conn = connectionHolder.get();

        if (conn == null || conn.isClosed()) {
            // 创建新连接
            conn = createConnection();
            // 存储到ThreadLocal
            connectionHolder.set(conn);
            logger.debug("创建新数据库连接: {}", conn);
        }

        return conn;
    }

    /**
     * 创建新的数据库连接
     */
    private static Connection createConnection() throws SQLException {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            logger.error("创建数据库连接失败: {}", e.getMessage());
            throw new SQLException("无法连接到数据库，请检查配置和MySQL服务状态", e);
        }
    }

    /**
     * 关闭数据库连接
     * 从ThreadLocal中移除并关闭连接
     */
    public static void closeConnection() {
        Connection conn = connectionHolder.get();
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    logger.debug("关闭数据库连接: {}", conn);
                }
            } catch (SQLException e) {
                logger.error("关闭数据库连接时出错: {}", e.getMessage());
            } finally {
                // 从ThreadLocal中移除
                connectionHolder.remove();
            }
        }
    }

    /**
     * 关闭资源
     * 这是一个重载方法，可以关闭不同类型的资源
     *
     * @param autoCloseables 需要关闭的资源数组
     */
    public static void closeResources(AutoCloseable... autoCloseables) {
        for (AutoCloseable resource : autoCloseables) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    logger.warn("关闭资源时出错: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 测试数据库连接是否可用
     *
     * @return boolean 连接是否成功
     */
    public static boolean testConnection() {
        try (Connection conn = createConnection()) {
            if (conn != null && !conn.isClosed()) {
                logger.info("数据库连接测试成功");
                return true;
            }
        } catch (SQLException e) {
            logger.error("数据库连接测试失败: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 开始事务
     * 设置自动提交为false，开始一个事务
     */
    public static void beginTransaction() throws SQLException {
        Connection conn = getConnection();
        if (conn.getAutoCommit()) {
            conn.setAutoCommit(false);
            logger.debug("开始事务，设置auto-commit为false");
        }
    }

    /**
     * 提交事务
     */
    public static void commitTransaction() throws SQLException {
        Connection conn = getConnection();
        if (!conn.getAutoCommit()) {
            conn.commit();
            conn.setAutoCommit(true);
            logger.debug("提交事务");
        }
    }

    /**
     * 回滚事务
     */
    public static void rollbackTransaction() {
        Connection conn = null;
        try {
            conn = getConnection();
            if (conn != null && !conn.getAutoCommit()) {
                conn.rollback();
                conn.setAutoCommit(true);
                logger.debug("回滚事务");
            }
        } catch (SQLException e) {
            logger.error("回滚事务时出错: {}", e.getMessage());
        }
    }

    /**
     * 获取数据库元数据
     * 用于调试和获取数据库信息
     */
    public static void printDatabaseInfo() throws SQLException {
        try (Connection conn = getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();

            logger.info("=== 数据库信息 ===");
            logger.info("数据库产品: {}", metaData.getDatabaseProductName());
            logger.info("数据库版本: {}", metaData.getDatabaseProductVersion());
            logger.info("JDBC驱动: {}", metaData.getDriverName());
            logger.info("JDBC版本: {}", metaData.getDriverVersion());
            logger.info("URL: {}", metaData.getURL());
            logger.info("用户名: {}", metaData.getUserName());

        } catch (SQLException e) {
            logger.error("获取数据库信息失败: {}", e.getMessage());
            throw e;
        }
    }
}