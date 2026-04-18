package com.example.supermarket.dao;

import com.example.supermarket.model.SaleRecord;
import com.example.supermarket.model.SaleItem;
import com.example.supermarket.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 销售数据访问对象
 * 负责销售记录和销售明细的CRUD操作
 * 使用事务确保数据一致性
 */
public class SaleDAO {
    private static final Logger logger = LoggerFactory.getLogger(SaleDAO.class);

    // 表名常量
    private static final String SALE_TABLE = "sales";
    private static final String SALE_DETAIL_TABLE = "sale_details";

    // 插入销售记录
    private static final String INSERT_SALE_SQL =
            "INSERT INTO " + SALE_TABLE + " (total_amount, cashier_id, sale_time) VALUES (?, ?, ?)";

    // 插入销售明细
    private static final String INSERT_SALE_DETAIL_SQL =
            "INSERT INTO " + SALE_DETAIL_TABLE + " (sale_id, product_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";

    // 查询所有销售记录
    private static final String SELECT_ALL_SALES_SQL =
            "SELECT * FROM " + SALE_TABLE + " ORDER BY sale_time DESC";

    // 根据ID查询销售记录
    private static final String SELECT_SALE_BY_ID_SQL =
            "SELECT * FROM " + SALE_TABLE + " WHERE sale_id = ?";

    // 查询销售明细
    private static final String SELECT_SALE_DETAILS_SQL =
            "SELECT sd.*, p.product_name " +
                    "FROM " + SALE_DETAIL_TABLE + " sd " +
                    "JOIN products p ON sd.product_id = p.product_id " +
                    "WHERE sd.sale_id = ?";

    // 按日期范围查询销售记录
    private static final String SELECT_SALES_BY_DATE_RANGE_SQL =
            "SELECT * FROM " + SALE_TABLE + " WHERE sale_time BETWEEN ? AND ? ORDER BY sale_time DESC";

    // 获取销售统计
    private static final String GET_SALES_STATISTICS_SQL =
            "SELECT " +
                    "COUNT(*) as total_sales, " +
                    "SUM(total_amount) as total_revenue, " +
                    "AVG(total_amount) as avg_amount " +
                    "FROM " + SALE_TABLE + " WHERE sale_time BETWEEN ? AND ?";

    // 获取商品销售排行榜
    private static final String GET_PRODUCT_SALES_RANK_SQL =
            "SELECT " +
                    "p.product_id, " +
                    "p.product_name, " +
                    "SUM(sd.quantity) as total_quantity, " +
                    "SUM(sd.subtotal) as total_sales " +
                    "FROM " + SALE_DETAIL_TABLE + " sd " +
                    "JOIN " + SALE_TABLE + " s ON sd.sale_id = s.sale_id " +
                    "JOIN products p ON sd.product_id = p.product_id " +
                    "WHERE s.sale_time BETWEEN ? AND ? " +
                    "GROUP BY p.product_id, p.product_name " +
                    "ORDER BY total_sales DESC";

    /**
     * 创建销售记录（包含事务处理）
     * 这是一个原子操作：插入销售记录 -> 插入销售明细 -> 更新商品库存
     *
     * @param saleRecord 销售记录对象
     * @param items 销售明细列表
     * @return int 销售记录ID，失败返回-1
     */
    public int createSaleRecord(SaleRecord saleRecord, List<SaleItem> items) {
        if (saleRecord == null || items == null || items.isEmpty()) {
            logger.warn("创建销售记录失败：参数为空");
            return -1;
        }

        Connection conn = null;
        PreparedStatement saleStmt = null;
        PreparedStatement detailStmt = null;
        PreparedStatement updateStockStmt = null;
        ResultSet generatedKeys = null;

        int saleId = -1;

        try {
            // 获取数据库连接
            conn = DatabaseConnection.getConnection();

            // 开始事务
            DatabaseConnection.beginTransaction();

            // 1. 插入销售记录
            saleStmt = conn.prepareStatement(INSERT_SALE_SQL, Statement.RETURN_GENERATED_KEYS);
            saleStmt.setBigDecimal(1, saleRecord.getTotalAmount());
            saleStmt.setString(2, saleRecord.getCashierId());
            saleStmt.setTimestamp(3, new Timestamp(saleRecord.getSaleTime().getTime()));

            int saleRows = saleStmt.executeUpdate();
            if (saleRows <= 0) {
                throw new SQLException("插入销售记录失败");
            }

            // 获取生成的主键（sale_id）
            generatedKeys = saleStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                saleId = generatedKeys.getInt(1);
                logger.debug("销售记录创建成功，ID: {}", saleId);
            } else {
                throw new SQLException("无法获取销售记录ID");
            }

            // 2. 插入销售明细
            detailStmt = conn.prepareStatement(INSERT_SALE_DETAIL_SQL);

            for (SaleItem item : items) {
                detailStmt.setInt(1, saleId);
                detailStmt.setString(2, item.getProductId());
                detailStmt.setInt(3, item.getQuantity());
                detailStmt.setBigDecimal(4, item.getUnitPrice());
                detailStmt.setBigDecimal(5, item.getSubtotal());

                detailStmt.addBatch(); // 添加到批处理
            }

            int[] detailResults = detailStmt.executeBatch();
            for (int result : detailResults) {
                if (result <= 0) {
                    throw new SQLException("插入销售明细失败");
                }
            }

            // 3. 更新商品库存
            updateStockStmt = conn.prepareStatement(
                    "UPDATE products SET stock = stock - ? WHERE product_id = ?"
            );

            for (SaleItem item : items) {
                updateStockStmt.setInt(1, item.getQuantity());
                updateStockStmt.setString(2, item.getProductId());
                updateStockStmt.addBatch();
            }

            int[] stockResults = updateStockStmt.executeBatch();
            for (int result : stockResults) {
                if (result <= 0) {
                    throw new SQLException("更新商品库存失败");
                }
            }

            // 提交事务
            DatabaseConnection.commitTransaction();
            logger.info("销售记录创建成功，ID: {}，总金额: {}，商品数量: {}",
                    saleId, saleRecord.getTotalAmount(), items.size());

            return saleId;

        } catch (SQLException e) {
            // 回滚事务
            DatabaseConnection.rollbackTransaction();
            logger.error("创建销售记录失败: {}", e.getMessage());
            return -1;

        } finally {
            // 关闭资源
            DatabaseConnection.closeResources(generatedKeys, saleStmt, detailStmt, updateStockStmt);
            DatabaseConnection.closeConnection();
        }
    }

    /**
     * 获取所有销售记录
     *
     * @return List<SaleRecord> 销售记录列表
     */
    public List<SaleRecord> getAllSales() {
        List<SaleRecord> sales = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(SELECT_ALL_SALES_SQL);

            while (rs.next()) {
                SaleRecord sale = resultSetToSaleRecord(rs);
                sales.add(sale);
            }

            logger.info("获取所有销售记录，共 {} 条", sales.size());
            return sales;

        } catch (SQLException e) {
            logger.error("获取所有销售记录失败: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            DatabaseConnection.closeResources(rs, stmt, conn);
        }
    }

    /**
     * 根据ID获取销售记录详情
     *
     * @param saleId 销售记录ID
     * @return SaleRecord 销售记录对象，包含明细
     */
    public SaleRecord getSaleWithDetails(int saleId) {
        SaleRecord saleRecord = null;
        Connection conn = null;
        PreparedStatement saleStmt = null;
        PreparedStatement detailStmt = null;
        ResultSet saleRs = null;
        ResultSet detailRs = null;

        try {
            conn = DatabaseConnection.getConnection();

            // 1. 查询销售记录
            saleStmt = conn.prepareStatement(SELECT_SALE_BY_ID_SQL);
            saleStmt.setInt(1, saleId);
            saleRs = saleStmt.executeQuery();

            if (saleRs.next()) {
                saleRecord = resultSetToSaleRecord(saleRs);

                // 2. 查询销售明细
                detailStmt = conn.prepareStatement(SELECT_SALE_DETAILS_SQL);
                detailStmt.setInt(1, saleId);
                detailRs = detailStmt.executeQuery();

                List<SaleItem> items = new ArrayList<>();
                while (detailRs.next()) {
                    SaleItem item = new SaleItem();
                    item.setSaleId(saleId);
                    item.setProductId(detailRs.getString("product_id"));
                    item.setProductName(detailRs.getString("product_name"));
                    item.setQuantity(detailRs.getInt("quantity"));
                    item.setUnitPrice(detailRs.getBigDecimal("unit_price"));
                    item.setSubtotal(detailRs.getBigDecimal("subtotal"));

                    items.add(item);
                }

                saleRecord.setItems(items);
            }

            if (saleRecord != null) {
                logger.debug("获取销售记录详情成功，ID: {}", saleId);
            } else {
                logger.debug("销售记录不存在，ID: {}", saleId);
            }

            return saleRecord;

        } catch (SQLException e) {
            logger.error("获取销售记录详情失败: {}", e.getMessage());
            return null;
        } finally {
            DatabaseConnection.closeResources(saleRs, saleStmt, detailRs, detailStmt, conn);
        }
    }

    /**
     * 按日期范围查询销售记录
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return List<SaleRecord> 销售记录列表
     */
    public List<SaleRecord> getSalesByDateRange(Date startDate, Date endDate) {
        List<SaleRecord> sales = new ArrayList<>();

        if (startDate == null || endDate == null) {
            logger.warn("按日期查询：日期参数为空");
            return sales;
        }

        if (startDate.after(endDate)) {
            logger.warn("按日期查询：开始日期晚于结束日期");
            return sales;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(SELECT_SALES_BY_DATE_RANGE_SQL);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SaleRecord sale = resultSetToSaleRecord(rs);
                sales.add(sale);
            }

            logger.info("按日期范围查询销售记录，从 {} 到 {}，共 {} 条",
                    startDate, endDate, sales.size());
            return sales;

        } catch (SQLException e) {
            logger.error("按日期范围查询销售记录失败: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 获取销售统计信息
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return Object[] 统计信息数组 [totalSales, totalRevenue, avgAmount]
     */
    public Object[] getSalesStatistics(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            logger.warn("获取销售统计：日期参数为空");
            return new Object[]{0, BigDecimal.ZERO, BigDecimal.ZERO};
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(GET_SALES_STATISTICS_SQL);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            if (rs.next()) {
                int totalSales = rs.getInt("total_sales");
                BigDecimal totalRevenue = rs.getBigDecimal("total_revenue");
                BigDecimal avgAmount = rs.getBigDecimal("avg_amount");

                // 处理可能的null值
                if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;
                if (avgAmount == null) avgAmount = BigDecimal.ZERO;

                logger.info("销售统计：总销售额 {} 笔，总金额 {}，平均金额 {}",
                        totalSales, totalRevenue, avgAmount);

                return new Object[]{totalSales, totalRevenue, avgAmount};
            }

            return new Object[]{0, BigDecimal.ZERO, BigDecimal.ZERO};

        } catch (SQLException e) {
            logger.error("获取销售统计失败: {}", e.getMessage());
            return new Object[]{0, BigDecimal.ZERO, BigDecimal.ZERO};
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 获取商品销售排行榜
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return List<Object[]> 排行榜列表，每个元素为[productId, productName, totalQuantity, totalSales]
     */
    public List<Object[]> getProductSalesRank(Date startDate, Date endDate) {
        List<Object[]> rankList = new ArrayList<>();

        if (startDate == null || endDate == null) {
            return rankList;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(GET_PRODUCT_SALES_RANK_SQL);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                String productId = rs.getString("product_id");
                String productName = rs.getString("product_name");
                int totalQuantity = rs.getInt("total_quantity");
                BigDecimal totalSales = rs.getBigDecimal("total_sales");

                if (totalSales == null) totalSales = BigDecimal.ZERO;

                rankList.add(new Object[]{productId, productName, totalQuantity, totalSales});
            }

            logger.info("获取商品销售排行榜，共 {} 个商品", rankList.size());
            return rankList;

        } catch (SQLException e) {
            logger.error("获取商品销售排行榜失败: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            DatabaseConnection.closeResources(rs, pstmt, conn);
        }
    }

    /**
     * 从ResultSet创建SaleRecord对象
     */
    private SaleRecord resultSetToSaleRecord(ResultSet rs) throws SQLException {
        SaleRecord saleRecord = new SaleRecord();

        saleRecord.setSaleId(rs.getInt("sale_id"));
        saleRecord.setTotalAmount(rs.getBigDecimal("total_amount"));
        saleRecord.setCashierId(rs.getString("cashier_id"));

        Timestamp saleTime = rs.getTimestamp("sale_time");
        if (saleTime != null) {
            saleRecord.setSaleTime(new Date(saleTime.getTime()));
        }

        return saleRecord;
    }

    /**
     * 删除销售记录（谨慎使用）
     * 注意：会级联删除销售明细
     *
     * @param saleId 销售记录ID
     * @return boolean 是否删除成功
     */
    public boolean deleteSale(int saleId) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement("DELETE FROM " + SALE_TABLE + " WHERE sale_id = ?");
            pstmt.setInt(1, saleId);

            int rows = pstmt.executeUpdate();
            boolean success = rows > 0;

            if (success) {
                logger.info("删除销售记录成功，ID: {}", saleId);
            } else {
                logger.warn("删除销售记录失败，记录可能不存在，ID: {}", saleId);
            }

            return success;

        } catch (SQLException e) {
            logger.error("删除销售记录失败: {}", e.getMessage());
            return false;
        } finally {
            DatabaseConnection.closeResources(pstmt);
        }
    }
}