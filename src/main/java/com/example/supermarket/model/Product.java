package com.example.supermarket.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品实体类
 * 作用：表示商品的基本信息，与数据库表对应
 */
public class Product {
    // 1. 定义私有属性 - 封装数据
    private String productId;      // 商品编号
    private String productName;    // 商品名称
    private BigDecimal price;      // 商品单价（使用BigDecimal避免精度问题）
    private int stock;            // 库存数量
    private String category;       // 商品类别
    private Date createTime;      // 创建时间
    private Date updateTime;      // 更新时间

    // 2. 构造方法 - 创建对象时初始化
    public Product() {
        // 无参构造方法，用于反射创建对象
    }

    public Product(String productId, String productName, BigDecimal price,
                   int stock, String category) {
        this.productId = productId;    // this指代当前对象
        this.productName = productName;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.createTime = new Date();  // 自动设置当前时间为创建时间
    }

    // 3. Getter和Setter方法 - 提供访问和修改属性的接口
    public String getProductId() {
        return productId;  // 返回商品ID
    }

    public void setProductId(String productId) {
        // 参数验证
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("商品ID不能为空");
        }
        this.productId = productId;  // 设置商品ID
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    // 4. toString方法 - 方便调试和显示
    @Override
    public String toString() {
        return String.format("商品[编号=%s, 名称=%s, 价格=%.2f, 库存=%d]",
                productId, productName, price, stock);
    }
}
