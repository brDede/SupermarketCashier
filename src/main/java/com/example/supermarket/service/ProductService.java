package com.example.supermarket.service;

import com.example.supermarket.dao.ProductDAO;
import com.example.supermarket.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务类
 * 作用：处理商品相关的业务逻辑，作为Controller和DAO之间的中间层
 * 包含参数验证、业务规则检查等功能
 */
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
    }

    /**
     * 添加新商品
     * 业务规则：
     * 1. 商品ID不能为空且不能重复
     * 2. 商品名称不能为空
     * 3. 价格必须大于0
     * 4. 库存不能为负数
     *
     * @param product 商品对象
     * @return boolean 是否添加成功
     */
    public boolean addProduct(Product product) {
        // 参数验证
        if (product == null) {
            logger.warn("添加商品失败：商品对象为空");
            return false;
        }

        // 验证商品ID
        if (product.getProductId() == null || product.getProductId().trim().isEmpty()) {
            logger.warn("添加商品失败：商品ID为空");
            return false;
        }

        // 验证商品名称
        if (product.getProductName() == null || product.getProductName().trim().isEmpty()) {
            logger.warn("添加商品失败：商品名称为空");
            return false;
        }

        // 验证价格
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("添加商品失败：价格必须大于0");
            return false;
        }

        // 验证库存
        if (product.getStock() < 0) {
            logger.warn("添加商品失败：库存不能为负数");
            return false;
        }

        // 检查商品ID是否已存在
        if (productDAO.exists(product.getProductId())) {
            logger.warn("添加商品失败：商品ID已存在 - {}", product.getProductId());
            return false;
        }

        // 调用DAO层保存商品
        boolean success = productDAO.addProduct(product);
        if (success) {
            logger.info("添加商品成功: {}", product.getProductId());
        }
        return success;
    }

    /**
     * 更新商品信息
     * 业务规则：
     * 1. 商品必须存在
     * 2. 商品名称不能为空
     * 3. 价格必须大于0
     *
     * @param product 商品对象
     * @return boolean 是否更新成功
     */
    public boolean updateProduct(Product product) {
        if (product == null) {
            logger.warn("更新商品失败：商品对象为空");
            return false;
        }

        // 验证商品是否存在
        if (!productDAO.exists(product.getProductId())) {
            logger.warn("更新商品失败：商品不存在 - {}", product.getProductId());
            return false;
        }

        // 验证商品名称
        if (product.getProductName() == null || product.getProductName().trim().isEmpty()) {
            logger.warn("更新商品失败：商品名称为空");
            return false;
        }

        // 验证价格
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("更新商品失败：价格必须大于0");
            return false;
        }

        boolean success = productDAO.updateProduct(product);
        if (success) {
            logger.info("更新商品成功: {}", product.getProductId());
        }
        return success;
    }

    /**
     * 删除商品
     * 业务规则：
     * 1. 商品必须存在
     * 2. 可以考虑添加库存检查（如库存不为0不允许删除）
     *
     * @param productId 商品ID
     * @return boolean 是否删除成功
     */
    public boolean deleteProduct(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("删除商品失败：商品ID为空");
            return false;
        }

        // 验证商品是否存在
        if (!productDAO.exists(productId)) {
            logger.warn("删除商品失败：商品不存在 - {}", productId);
            return false;
        }

        boolean success = productDAO.deleteProduct(productId);
        if (success) {
            logger.info("删除商品成功: {}", productId);
        }
        return success;
    }

    /**
     * 根据ID查询商品
     *
     * @param productId 商品ID
     * @return Product 商品对象，不存在返回null
     */
    public Product getProductById(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return null;
        }
        return productDAO.getProductById(productId);
    }

    /**
     * 获取所有商品
     *
     * @return List<Product> 商品列表
     */
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    /**
     * 根据名称搜索商品
     *
     * @param keyword 关键词
     * @return List<Product> 商品列表
     */
    public List<Product> searchProducts(String keyword) {
        return productDAO.searchByName(keyword);
    }

    /**
     * 根据类别查询商品
     *
     * @param category 商品类别
     * @return List<Product> 商品列表
     */
    public List<Product> getProductsByCategory(String category) {
        return productDAO.getProductsByCategory(category);
    }

    /**
     * 增加商品库存
     *
     * @param productId 商品ID
     * @param amount 增加数量（必须为正数）
     * @return boolean 是否成功
     */
    public boolean increaseStock(String productId, int amount) {
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("增加库存失败：商品ID为空");
            return false;
        }

        if (amount <= 0) {
            logger.warn("增加库存失败：数量必须大于0");
            return false;
        }

        boolean success = productDAO.updateStock(productId, amount);
        if (success) {
            logger.info("增加商品库存成功: {}，数量: {}", productId, amount);
        }
        return success;
    }

    /**
     * 减少商品库存
     *
     * @param productId 商品ID
     * @param amount 减少数量（必须为正数）
     * @return boolean 是否成功
     */
    public boolean decreaseStock(String productId, int amount) {
        if (productId == null || productId.trim().isEmpty()) {
            logger.warn("减少库存失败：商品ID为空");
            return false;
        }

        if (amount <= 0) {
            logger.warn("减少库存失败：数量必须大于0");
            return false;
        }

        // 检查库存是否充足
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            logger.warn("减少库存失败：商品不存在 - {}", productId);
            return false;
        }

        if (product.getStock() < amount) {
            logger.warn("减少库存失败：库存不足，当前库存: {}，需要: {}",
                    product.getStock(), amount);
            return false;
        }

        boolean success = productDAO.updateStock(productId, -amount);
        if (success) {
            logger.info("减少商品库存成功: {}，数量: {}", productId, amount);
        }
        return success;
    }

    /**
     * 检查商品是否存在
     *
     * @param productId 商品ID
     * @return boolean 是否存在
     */
    public boolean exists(String productId) {
        return productDAO.exists(productId);
    }

    /**
     * 获取商品总数
     *
     * @return int 商品总数
     */
    public int getTotalCount() {
        return productDAO.getTotalCount();
    }
}
