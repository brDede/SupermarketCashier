package com.example.supermarket.dao;

import com.example.supermarket.model.Product;
import com.example.supermarket.model.SaleRecord;
import com.example.supermarket.model.SaleItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品数据访问对象
 * 负责商品数据的CRUD操作（Create, Read, Update, Delete）
 * 使用PreparedStatement防止SQL注入
 */
public class ProductDAO {
    private static final Logger logger = LoggerFactory.getLogger(ProductDAO.class);

    // SQL语句常量
    private static final String TABLE_NAME = "products";

    // 插入商品
    private static final String INSERT_SQL =
            "INSERT INTO " + TABLE_NAME + " (product_id, product_name, price, stock, category) VALUES (?, ?, ?, ?, ?)";

    // 查询所有商品
    private static final String SELECT_ALL_SQL =
            "SELECT * FROM " + TABLE_NAME + " ORDER BY product_id";

    // 根据ID查询商品
    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM " + TABLE_NAME + " WHERE product_id = ?";

    // 更新商品信息
    private static final String UPDATE_SQL =
            "UPDATE " + TABLE_NAME + " SET product_name = ?, price = ?, stock = ?, category = ? WHERE product_id = ?";

    // 删除商品
    private static final String DELETE_SQL =
            "DELETE FROM " + TABLE_NAME + " WHERE product_id = ?";

    // 根据名称模糊查询
    private static final String SEARCH_BY_NAME_SQL =
            "SELECT * FROM " + TABLE_NAME + " WHERE product_name LIKE ? ORDER BY product_id";

    // 根据类别查询
    private static final String SELECT_BY_CATEGORY_SQL =
            "SELECT * FROM " + TABLE_NAME + " WHERE category = ? ORDER BY product_id";

    // 更新库存
    private static final String UPDATE_STOCK_SQL =
            "UPDATE " + TABLE_NAME + " SET stock = stock + ? WHERE product_id = ?";

    // 检查商品是否存在
    private static final String EXISTS_SQL =
            "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE product_id = ?";

    /**
     * 添加商品
     *
     * @param product 商品对象
     * @return boolean 是否添加成功
     */
    public boolean addProduct(Product product) {
        if (product == null) {
            logger.warn("添加商品失败：商品对象为空");
            return false;
        }

        // 检查商品ID是否已存在
        if (exists(product.getProductId())) {
            logger.warn("添加商品失败：商品ID已存在 - {}", product.getProductId());
            return false;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(INSERT_SQL);

            // 设置参数
            pstmt.setString(1, product.getProductId());
            pstmt.setString(2, product.getProductName());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getStock());
            pstmt.setString(5, product.getCategory());

            int rows = pstmt.executeUpdate();
            boolean success = rows > 0;

            if (success) {
                logger.info("添加商品成功: {}", product.getProductId());
            } else {
                logger.warn("添加商品失败，影响行数: {}", rows);
            }

            return success;

        } catch (SQLException e) {
            logger.error("添加商品时发生SQL异常: {}", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(pstmt);
            // 注意：这里不关闭Connection，由调用者管理事务
        }
    }

    /**
     * 获取所有商品
     *
     * @return List<Product> 商品列表
     */
    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(SELECT_ALL_SQL);

            while (rs.next()) {
                Product product = resultSetToProduct(rs);
                productList.add(product);
            }

            logger.info("获取所有商品，共 {} 条记录", productList.size());
            return productList;

        } catch (SQLException e) {
            logger.error("获取所有商品时发生SQL异常: {}", e.getMessage());
            return new ArrayList<>(); // 返回空列表而不是null
        } finally {
            DatabaseConnection.closeResources(rs, stmt, conn);
        }
    }

    /**
     * 根据ID查询商品
     *
     * @param productId 商品ID
     * @return Product 商品对象，如果不存在返回null
     */
    public Product getProductById(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("查询商品失败：商品ID为空");
            return null;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_BY_ID_SQL);
            pstmt.setString(1, productId.trim());
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Product product = resultSetToProduct(rs);
                logger.debug("查询商品成功: {}", productId);
                return product;
            } else {
                logger.debug("商品不存在: {}", productId);
                return null;
            }

        } catch (SQLException e) {
            logger.error("根据ID查询商品时发生SQL异常: {}", e.getMessage());
            return null;
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 更新商品信息
     *
     * @param product 商品对象
     * @return boolean 是否更新成功
     */
    public boolean updateProduct(Product product) {
        if (product == null) {
            logger.warn("更新商品失败：商品对象为空");
            return false;
        }

        // 检查商品是否存在
        if (!exists(product.getProductId())) {
            logger.warn("更新商品失败：商品不存在 - {}", product.getProductId());
            return false;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_SQL);

            pstmt.setString(1, product.getProductName());
            pstmt.setBigDecimal(2, product.getPrice());
            pstmt.setInt(3, product.getStock());
            pstmt.setString(4, product.getCategory());
            pstmt.setString(5, product.getProductId());

            int rows = pstmt.executeUpdate();
            boolean success = rows > 0;

            if (success) {
                logger.info("更新商品成功: {}", product.getProductId());
            } else {
                logger.warn("更新商品失败，影响行数: {}", rows);
            }

            return success;

        } catch (SQLException e) {
            logger.error("更新商品时发生SQL异常: {}", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(pstmt);
        }
    }

    /**
     * 删除商品
     *
     * @param productId 商品ID
     * @return boolean 是否删除成功
     */
    public boolean deleteProduct(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("删除商品失败：商品ID为空");
            return false;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(DELETE_SQL);
            pstmt.setString(1, productId.trim());

            int rows = pstmt.executeUpdate();
            boolean success = rows > 0;

            if (success) {
                logger.info("删除商品成功: {}", productId);
            } else {
                logger.warn("删除商品失败，商品可能不存在: {}", productId);
            }

            return success;

        } catch (SQLException e) {
            logger.error("删除商品时发生SQL异常: {}", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(pstmt);
        }
    }

    /**
     * 根据商品名称模糊查询
     *
     * @param keyword 关键词
     * @return List<Product> 商品列表
     */
    public List<Product> searchByName(String keyword) {
        List<Product> productList = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            logger.warn("模糊查询：关键词为空，返回所有商品");
            return getAllProducts();
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(SEARCH_BY_NAME_SQL);
            pstmt.setString(1, "%" + keyword.trim() + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Product product = resultSetToProduct(rs);
                productList.add(product);
            }

            logger.info("根据名称模糊查询 '{}'，找到 {} 条记录", keyword, productList.size());
            return productList;

        } catch (SQLException e) {
            logger.error("模糊查询时发生SQL异常: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 根据类别查询商品
     *
     * @param category 商品类别
     * @return List<Product> 商品列表
     */
    public List<Product> getProductsByCategory(String category) {
        List<Product> productList = new ArrayList<>();

        if (category == null || category.trim().isEmpty()) {
            logger.warn("按类别查询：类别为空，返回空列表");
            return productList;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_BY_CATEGORY_SQL);
            pstmt.setString(1, category.trim());
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Product product = resultSetToProduct(rs);
                productList.add(product);
            }

            logger.info("根据类别查询 '{}'，找到 {} 条记录", category, productList.size());
            return productList;

        } catch (SQLException e) {
            logger.error("按类别查询时发生SQL异常: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 更新商品库存
     * 正数表示增加库存，负数表示减少库存
     *
     * @param productId 商品ID
     * @param delta 库存变化量
     * @return boolean 是否更新成功
     */
    public boolean updateStock(String productId, int delta) {
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("更新库存失败：商品ID为空");
            return false;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(UPDATE_STOCK_SQL);
            pstmt.setInt(1, delta);
            pstmt.setString(2, productId.trim());

            int rows = pstmt.executeUpdate();
            boolean success = rows > 0;

            if (success) {
                String action = delta > 0 ? "增加" : "减少";
                logger.info("{}商品库存成功: {}，变化量: {}", action, productId, delta);
            } else {
                logger.warn("更新库存失败，商品可能不存在: {}", productId);
            }

            return success;

        } catch (SQLException e) {
            logger.error("更新库存时发生SQL异常: {}", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(pstmt);
        }
    }

    /**
     * 检查商品是否存在
     *
     * @param productId 商品ID
     * @return boolean 是否存在
     */
    public boolean exists(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return false;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(EXISTS_SQL);
            pstmt.setString(1, productId.trim());
            rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }

            return false;

        } catch (SQLException e) {
            logger.error("检查商品是否存在时发生SQL异常: {}", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 获取商品总数
     *
     * @return int 商品总数
     */
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM " + TABLE_NAME;

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            logger.error("获取商品总数时发生SQL异常: {}", e.getMessage());
            return 0;
        } finally {
            DatabaseConnection.closeResources(rs, stmt, conn);
        }
    }

    /**
     * 从ResultSet创建Product对象
     * 私有方法，用于封装结果集转换逻辑
     */
    private Product resultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();

        product.setProductId(rs.getString("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        product.setCategory(rs.getString("category"));

        // 处理可能为null的日期字段
        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            product.setCreateTime(new java.util.Date(createTime.getTime()));
        }

        Timestamp updateTime = rs.getTimestamp("update_time");
        if (updateTime != null) {
            product.setUpdateTime(new java.util.Date(updateTime.getTime()));
        }

        return product;
    }
}