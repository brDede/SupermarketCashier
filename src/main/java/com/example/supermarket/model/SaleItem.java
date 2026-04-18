package com.example.supermarket.model;

import java.math.BigDecimal;

/**
 * 销售明细实体类
 * 作用：表示销售记录中的单个商品项
 */
public class SaleItem {
    // 明细ID（主键，自增）
    private int detailId;

    // 关联的销售记录ID
    private int saleId;

    // 商品ID
    private String productId;

    // 商品名称（冗余存储，方便查询显示）
    private String productName;

    // 购买数量
    private int quantity;

    // 商品单价（记录销售时的价格）
    private BigDecimal unitPrice;

    // 小计金额（单价 × 数量）
    private BigDecimal subtotal;

    // 构造方法
    public SaleItem() {
    }

    public SaleItem(String productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice.multiply(new BigDecimal(quantity));
    }

    // Getter和Setter方法
    public int getDetailId() {
        return detailId;
    }

    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        // 更新小计
        if (this.unitPrice != null) {
            this.subtotal = this.unitPrice.multiply(new BigDecimal(quantity));
        }
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // 更新小计
        if (this.quantity > 0) {
            this.subtotal = unitPrice.multiply(new BigDecimal(this.quantity));
        }
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    // 计算小计
    public void calculateSubtotal() {
        if (this.unitPrice != null && this.quantity > 0) {
            this.subtotal = this.unitPrice.multiply(new BigDecimal(this.quantity));
        }
    }

    @Override
    public String toString() {
        return String.format("销售明细[商品=%s, 数量=%d, 单价=%.2f, 小计=%.2f]",
                productName != null ? productName : productId,
                quantity, unitPrice, subtotal);
    }
}
