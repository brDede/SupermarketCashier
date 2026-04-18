package com.example.supermarket.service;

import com.example.supermarket.dao.ProductDAO;
import com.example.supermarket.dao.SaleDAO;
import com.example.supermarket.model.Product;
import com.example.supermarket.model.SaleItem;
import com.example.supermarket.model.SaleRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 收银服务类
 * 作用：处理收银相关的业务逻辑，包括购物车管理、结账等
 */
public class CashierService {
    private static final Logger logger = LoggerFactory.getLogger(CashierService.class);

    private final ProductDAO productDAO;
    private final SaleDAO saleDAO;

    // 购物车：商品ID -> 数量
    private final Map<String, Integer> cart;

    // 当前收银员ID
    private String cashierId;

    public CashierService() {
        this.productDAO = new ProductDAO();
        this.saleDAO = new SaleDAO();
        this.cart = new HashMap<>();
        this.cashierId = "ADMIN";  // 默认收银员
    }

    public CashierService(String cashierId) {
        this();
        this.cashierId = cashierId;
    }

    /**
     * 添加商品到购物车
     * 逻辑：检查库存 -> 更新购物车
     *
     * @param productId 商品ID
     * @param quantity 数量
     * @return boolean 是否添加成功
     */
    public boolean addToCart(String productId, int quantity) {
        // 1. 验证参数
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("添加到购物车失败：商品ID为空");
            return false;
        }

        if (quantity <= 0) {
            logger.warn("添加到购物车失败：数量必须大于0");
            return false;
        }

        // 2. 查询商品信息
        Product product = productDAO.getProductById(productId.trim());
        if (product == null) {
            logger.warn("添加到购物车失败：商品不存在 - {}", productId);
            return false;
        }

        // 3. 检查库存是否充足
        int currentInCart = cart.getOrDefault(productId, 0);
        if (currentInCart + quantity > product.getStock()) {
            logger.warn("添加到购物车失败：库存不足，当前库存: {}，购物车已有: {}，需要添加: {}",
                    product.getStock(), currentInCart, quantity);
            return false;
        }

        // 4. 更新购物车
        cart.put(productId, currentInCart + quantity);
        logger.info("添加商品到购物车成功: {}，数量: {}，购物车该商品总数: {}",
                productId, quantity, currentInCart + quantity);
        return true;
    }

    /**
     * 从购物车移除商品
     *
     * @param productId 商品ID
     * @param quantity 数量（如果为0或大于等于当前数量，则移除全部）
     * @return boolean 是否移除成功
     */
    public boolean removeFromCart(String productId, int quantity) {
        if (!cart.containsKey(productId)) {
            logger.warn("从购物车移除失败：商品不在购物车中 - {}", productId);
            return false;
        }

        int currentQuantity = cart.get(productId);
        if (quantity <= 0 || quantity >= currentQuantity) {
            cart.remove(productId);
            logger.info("从购物车移除商品成功: {}，移除全部", productId);
        } else {
            cart.put(productId, currentQuantity - quantity);
            logger.info("从购物车移除商品成功: {}，移除数量: {}，剩余: {}",
                    productId, quantity, currentQuantity - quantity);
        }
        return true;
    }

    /**
     * 清空购物车
     */
    public void clearCart() {
        cart.clear();
        logger.info("购物车已清空");
    }

    /**
     * 获取购物车内容
     *
     * @return Map<String, Integer> 购物车内容
     */
    public Map<String, Integer> getCart() {
        return new HashMap<>(cart);  // 返回副本，防止外部修改
    }

    /**
     * 获取购物车商品数量
     *
     * @return int 商品种类数
     */
    public int getCartItemCount() {
        return cart.size();
    }

    /**
     * 获取购物车商品总件数
     *
     * @return int 总件数
     */
    public int getCartTotalQuantity() {
        return cart.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * 计算总金额
     * 逻辑：遍历购物车 -> 计算每种商品小计 -> 累加得到总金额
     *
     * @return BigDecimal 总金额
     */
    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = productDAO.getProductById(productId);
            if (product != null) {
                // 小计 = 单价 × 数量
                BigDecimal subTotal = product.getPrice().multiply(
                        new BigDecimal(quantity));
                total = total.add(subTotal);
            }
        }

        return total;
    }

    /**
     * 获取购物车详细信息
     *
     * @return List<CartItem> 购物车明细
     */
    public List<CartItem> getCartDetails() {
        List<CartItem> details = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = productDAO.getProductById(productId);
            if (product != null) {
                CartItem item = new CartItem();
                item.setProductId(productId);
                item.setProductName(product.getProductName());
                item.setPrice(product.getPrice());
                item.setQuantity(quantity);
                item.setSubtotal(product.getPrice().multiply(new BigDecimal(quantity)));
                details.add(item);
            }
        }

        return details;
    }

    /**
     * 结账
     * 逻辑：验证 -> 创建销售记录 -> 清空购物车
     *
     * @return int 销售记录ID，失败返回-1
     */
    public int checkout() {
        // 1. 验证购物车不为空
        if (cart.isEmpty()) {
            logger.warn("结账失败：购物车为空");
            return -1;
        }

        // 2. 再次检查库存（防止并发问题）
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Product product = productDAO.getProductById(entry.getKey());
            if (product == null) {
                logger.warn("结账失败：商品不存在 - {}", entry.getKey());
                return -1;
            }
            if (product.getStock() < entry.getValue()) {
                logger.warn("结账失败：库存不足 - {}，当前库存: {}，需要: {}",
                        entry.getKey(), product.getStock(), entry.getValue());
                return -1;
            }
        }

        // 3. 创建销售记录和销售明细
        BigDecimal totalAmount = calculateTotal();
        SaleRecord saleRecord = new SaleRecord(totalAmount, cashierId);

        List<SaleItem> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = productDAO.getProductById(productId);
            SaleItem item = new SaleItem();
            item.setProductId(productId);
            item.setProductName(product.getProductName());
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());
            item.setSubtotal(product.getPrice().multiply(new BigDecimal(quantity)));

            items.add(item);
        }

        // 4. 调用DAO层保存销售记录（包含事务处理）
        int saleId = saleDAO.createSaleRecord(saleRecord, items);

        if (saleId > 0) {
            logger.info("结账成功，销售记录ID: {}，总金额: {}，商品种类: {}",
                    saleId, totalAmount, cart.size());
            // 5. 清空购物车
            cart.clear();
        } else {
            logger.error("结账失败：创建销售记录失败");
        }

        return saleId;
    }

    /**
     * 设置收银员ID
     *
     * @param cashierId 收银员ID
     */
    public void setCashierId(String cashierId) {
        this.cashierId = cashierId;
    }

    /**
     * 获取收银员ID
     *
     * @return String 收银员ID
     */
    public String getCashierId() {
        return cashierId;
    }

    /**
     * 购物车项内部类
     */
    public static class CartItem {
        private String productId;
        private String productName;
        private BigDecimal price;
        private int quantity;
        private BigDecimal subtotal;

        // Getters and Setters
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    }
}
