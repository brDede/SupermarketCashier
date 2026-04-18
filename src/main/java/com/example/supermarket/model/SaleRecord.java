package com.example.supermarket.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 销售记录实体类
 * 作用：表示一次销售的完整信息，包括销售主记录和销售明细
 */
public class SaleRecord {
    // 销售记录ID（主键，自增）
    private int saleId;

    // 销售总金额
    private BigDecimal totalAmount;

    // 收银员ID
    private String cashierId;

    // 销售时间
    private Date saleTime;

    // 销售明细列表（一个销售记录包含多个商品）
    private List<SaleItem> items;

    // 构造方法
    public SaleRecord() {
        this.saleTime = new Date();  // 默认当前时间
        this.items = new ArrayList<>();
    }

    public SaleRecord(BigDecimal totalAmount, String cashierId) {
        this();
        this.totalAmount = totalAmount;
        this.cashierId = cashierId;
    }

    // Getter和Setter方法
    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCashierId() {
        return cashierId;
    }

    public void setCashierId(String cashierId) {
        this.cashierId = cashierId;
    }

    public Date getSaleTime() {
        return saleTime;
    }

    public void setSaleTime(Date saleTime) {
        this.saleTime = saleTime;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }

    // 添加销售明细
    public void addItem(SaleItem item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.add(item);
    }

    // 计算商品总数
    public int getTotalQuantity() {
        if (items == null) return 0;
        return items.stream().mapToInt(SaleItem::getQuantity).sum();
    }

    @Override
    public String toString() {
        return String.format("销售记录[ID=%d, 金额=%.2f, 时间=%s, 商品数=%d]",
                saleId, totalAmount, saleTime, getTotalQuantity());
    }
}
