package com.example.supermarket.service;

import com.example.supermarket.dao.SaleDAO;
import com.example.supermarket.model.SaleRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 报表服务类
 * 作用：处理销售统计、报表生成等业务逻辑
 */
public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);

    private final SaleDAO saleDAO;

    public ReportService() {
        this.saleDAO = new SaleDAO();
    }

    /**
     * 获取今日销售统计
     *
     * @return SalesStatistics 销售统计对象
     */
    public SalesStatistics getTodaySales() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startDate = cal.getTime();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endDate = cal.getTime();

        return getSalesStatistics(startDate, endDate);
    }

    /**
     * 获取本周销售统计
     *
     * @return SalesStatistics 销售统计对象
     */
    public SalesStatistics getThisWeekSales() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startDate = cal.getTime();

        cal.add(Calendar.DAY_OF_WEEK, 6);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endDate = cal.getTime();

        return getSalesStatistics(startDate, endDate);
    }

    /**
     * 获取本月销售统计
     *
     * @return SalesStatistics 销售统计对象
     */
    public SalesStatistics getThisMonthSales() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startDate = cal.getTime();

        cal.add(Calendar.MONTH, 1);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endDate = cal.getTime();

        return getSalesStatistics(startDate, endDate);
    }

    /**
     * 获取指定日期范围的销售统计
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return SalesStatistics 销售统计对象
     */
    public SalesStatistics getSalesStatistics(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            logger.warn("获取销售统计失败：日期参数为空");
            return new SalesStatistics(0, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        if (startDate.after(endDate)) {
            logger.warn("获取销售统计失败：开始日期晚于结束日期");
            return new SalesStatistics(0, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        Object[] stats = saleDAO.getSalesStatistics(startDate, endDate);

        int totalSales = (int) stats[0];
        BigDecimal totalRevenue = (BigDecimal) stats[1];
        BigDecimal avgAmount = (BigDecimal) stats[2];

        logger.info("获取销售统计成功：{} 到 {}，共 {} 笔，总金额 {}",
                startDate, endDate, totalSales, totalRevenue);

        return new SalesStatistics(totalSales, totalRevenue, avgAmount);
    }

    /**
     * 获取指定日期范围的销售记录
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return List<SaleRecord> 销售记录列表
     */
    public List<SaleRecord> getSalesByDateRange(Date startDate, Date endDate) {
        return saleDAO.getSalesByDateRange(startDate, endDate);
    }

    /**
     * 获取商品销售排行榜
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param topN 前N名
     * @return List<ProductSalesRank> 排行榜列表
     */
    public List<ProductSalesRank> getProductSalesRank(Date startDate, Date endDate, int topN) {
        List<Object[]> rankData = saleDAO.getProductSalesRank(startDate, endDate);

        List<ProductSalesRank> ranks = new java.util.ArrayList<>();
        int count = 0;
        for (Object[] data : rankData) {
            if (count >= topN) break;

            String productId = (String) data[0];
            String productName = (String) data[1];
            int totalQuantity = (int) data[2];
            BigDecimal totalSales = (BigDecimal) data[3];

            ranks.add(new ProductSalesRank(productId, productName, totalQuantity, totalSales));
            count++;
        }

        logger.info("获取商品销售排行榜成功：{} 到 {}，前 {} 名", startDate, endDate, ranks.size());
        return ranks;
    }

    /**
     * 获取今日商品销售排行榜
     *
     * @param topN 前N名
     * @return List<ProductSalesRank> 排行榜列表
     */
    public List<ProductSalesRank> getTodayProductRank(int topN) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startDate = cal.getTime();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endDate = cal.getTime();

        return getProductSalesRank(startDate, endDate, topN);
    }

    /**
     * 销售统计内部类
     */
    public static class SalesStatistics {
        private final int totalSales;          // 销售笔数
        private final BigDecimal totalRevenue; // 总销售额
        private final BigDecimal avgAmount;    // 平均客单价

        public SalesStatistics(int totalSales, BigDecimal totalRevenue, BigDecimal avgAmount) {
            this.totalSales = totalSales;
            this.totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO;
            this.avgAmount = avgAmount != null ? avgAmount : BigDecimal.ZERO;
        }

        public int getTotalSales() {
            return totalSales;
        }

        public BigDecimal getTotalRevenue() {
            return totalRevenue;
        }

        public BigDecimal getAvgAmount() {
            return avgAmount;
        }

        @Override
        public String toString() {
            return String.format("销售统计[笔数=%d, 总额=%.2f, 均价=%.2f]",
                    totalSales, totalRevenue, avgAmount);
        }
    }

    /**
     * 商品销售排行内部类
     */
    public static class ProductSalesRank {
        private final String productId;
        private final String productName;
        private final int totalQuantity;
        private final BigDecimal totalSales;

        public ProductSalesRank(String productId, String productName,
                                int totalQuantity, BigDecimal totalSales) {
            this.productId = productId;
            this.productName = productName;
            this.totalQuantity = totalQuantity;
            this.totalSales = totalSales != null ? totalSales : BigDecimal.ZERO;
        }

        public String getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public int getTotalQuantity() {
            return totalQuantity;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }

        @Override
        public String toString() {
            return String.format("%s - %s (数量: %d, 金额: %.2f)",
                    productId, productName, totalQuantity, totalSales);
        }
    }
}
