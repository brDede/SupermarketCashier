package com.example.supermarket.ui;

import com.example.supermarket.service.CashierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Vector;

/**
 * 收银面板
 * 作用：提供商品收银结账功能界面
 */
public class CashierPanel extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(CashierPanel.class);

    private CashierService cashierService;

    // 输入组件
    private JTextField productIdField;
    private JTextField quantityField;

    // 显示组件
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JTextArea receiptArea;
    private JLabel totalLabel;

    // 按钮
    private JButton addButton;
    private JButton removeButton;
    private JButton checkoutButton;
    private JButton clearButton;

    public CashierPanel() {
        cashierService = new CashierService();
        initUI();
        logger.info("收银面板初始化完成");
    }

    /**
     * 初始化界面
     */
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建左侧面板（输入和购物车）
        JPanel leftPanel = createLeftPanel();
        add(leftPanel, BorderLayout.CENTER);

        // 创建右侧面板（收银和小票）
        JPanel rightPanel = createRightPanel();
        add(rightPanel, BorderLayout.EAST);
    }

    /**
     * 创建左侧面板
     */
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // 顶部输入面板
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("商品录入"));

        productIdField = new JTextField(15);
        quantityField = new JTextField("1", 15);
        addButton = new JButton("添加到购物车");
//      addButton.setBackground(new Color(40, 167, 69));
//      addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("微软雅黑", Font.BOLD, 14));

        inputPanel.add(new JLabel("商品编号:"));
        inputPanel.add(productIdField);
        inputPanel.add(new JLabel("数量:"));
        inputPanel.add(quantityField);
        inputPanel.add(new JLabel(""));
        inputPanel.add(addButton);

        panel.add(inputPanel, BorderLayout.NORTH);

        // 中间购物车表格
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("购物车"));

        String[] columnNames = {"商品编号", "商品名称", "单价", "数量", "小计"};
        cartTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        cartTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(cartTable);
        cartPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(cartPanel, BorderLayout.CENTER);

        // 底部操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        removeButton = new JButton("移除选中");
//        removeButton.setBackground(new Color(255, 193, 7));
//
        clearButton = new JButton("清空购物车");
//        clearButton.setBackground(new Color(108, 117, 125));
//        clearButton.setForeground(Color.WHITE);

        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 绑定事件
        addButton.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeFromCart());
        clearButton.addActionListener(e -> clearCart());

        // 回车键快捷添加
        productIdField.addActionListener(e -> quantityField.requestFocusInWindow());
        quantityField.addActionListener(e -> addToCart());

        return panel;
    }

    /**
     * 创建右侧面板
     */
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(BorderFactory.createTitledBorder("收银结算"));

        // 小票显示区域
        receiptArea = new JTextArea(20, 25);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setText("  欢迎使用超市收银系统\n" +
                "===========================\n" +
                "\n" +
                "购物车为空，请添加商品\n");

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 总金额显示
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        totalLabel = new JLabel("总计: ¥0.00");
        totalLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        totalLabel.setForeground(new Color(220, 53, 69));
        totalPanel.add(totalLabel);

        panel.add(totalPanel, BorderLayout.NORTH);

        // 结账按钮
        checkoutButton = new JButton("结账");
        checkoutButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
//        checkoutButton.setBackground(new Color(0, 123, 255));
//        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.setPreferredSize(new Dimension(250, 50));

        JPanel checkoutPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        checkoutPanel.add(checkoutButton);
        panel.add(checkoutPanel, BorderLayout.SOUTH);

        checkoutButton.addActionListener(e -> checkout());

        return panel;
    }

    /**
     * 添加到购物车
     */
    private void addToCart() {
        String productId = productIdField.getText().trim();
        String quantityStr = quantityField.getText().trim();

        if (productId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "请输入商品编号", "输入错误",
                    JOptionPane.WARNING_MESSAGE);
            productIdField.requestFocusInWindow();
            return;
        }

        try {
            int quantity = quantityStr.isEmpty() ? 1 : Integer.parseInt(quantityStr);

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "数量必须大于0", "输入错误",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success = cashierService.addToCart(productId, quantity);

            if (success) {
                logger.info("添加商品到购物车: {} x {}", productId, quantity);
                updateCartDisplay();
                productIdField.setText("");
                quantityField.setText("1");
                productIdField.requestFocusInWindow();
            } else {
                JOptionPane.showMessageDialog(this,
                        "添加失败，请检查商品编号是否正确或库存是否充足", "添加失败",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "请输入有效的数量", "输入错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 从购物车移除
     */
    private void removeFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "请先选择要移除的商品", "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String productId = (String) cartTableModel.getValueAt(selectedRow, 0);
        cashierService.removeFromCart(productId, 0);  // 0表示移除全部

        updateCartDisplay();
        logger.info("从购物车移除商品: {}", productId);
    }

    /**
     * 清空购物车
     */
    private void clearCart() {
        if (cashierService.getCartItemCount() == 0) {
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要清空购物车吗？", "确认",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            cashierService.clearCart();
            updateCartDisplay();
            logger.info("清空购物车");
        }
    }

    /**
     * 更新购物车显示
     */
    private void updateCartDisplay() {
        // 更新表格
        cartTableModel.setRowCount(0);

        List<CashierService.CartItem> items = cashierService.getCartDetails();
        for (CashierService.CartItem item : items) {
            Vector<Object> row = new Vector<>();
            row.add(item.getProductId());
            row.add(item.getProductName());
            row.add(item.getPrice());
            row.add(item.getQuantity());
            row.add(item.getSubtotal());
            cartTableModel.addRow(row);
        }

        // 更新总金额
        BigDecimal total = cashierService.calculateTotal();
        totalLabel.setText(String.format("总计: ¥%.2f", total));

        // 更新小票预览
        updateReceiptPreview(items, total);
    }

    /**
     * 更新小票预览
     */
    private void updateReceiptPreview(List<CashierService.CartItem> items, BigDecimal total) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("     超市收银系统\n");
        receipt.append("===========================\n");
        receipt.append(String.format("时间: %s\n", java.time.LocalDateTime.now()));
        receipt.append(String.format("收银员: %s\n", cashierService.getCashierId()));
        receipt.append("---------------------------\n");

        if (items.isEmpty()) {
            receipt.append("购物车为空\n");
        } else {
            for (CashierService.CartItem item : items) {
                receipt.append(String.format("%-12s %2d x %6.2f\n",
                        item.getProductName(),
                        item.getQuantity(),
                        item.getPrice()));
                receipt.append(String.format("            小计: %8.2f\n", item.getSubtotal()));
            }
        }

        receipt.append("---------------------------\n");
        receipt.append(String.format("总计:           %10.2f\n", total));
        receipt.append("===========================\n");
        receipt.append("   谢谢惠顾，欢迎下次光临！\n");

        receiptArea.setText(receipt.toString());
    }

    /**
     * 结账
     */
    private void checkout() {
        if (cashierService.getCartItemCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "购物车为空，无法结账", "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal total = cashierService.calculateTotal();

        // 显示确认对话框
        int result = JOptionPane.showConfirmDialog(this,
                String.format("确认结账？\n\n商品种类: %d\n总件数: %d\n总金额: ¥%.2f",
                        cashierService.getCartItemCount(),
                        cashierService.getCartTotalQuantity(),
                        total),
                "确认结账",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            int saleId = cashierService.checkout();

            if (saleId > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("结账成功！\n\n销售单号: %d\n总金额: ¥%.2f",
                                saleId, total),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);

                // 打印小票（可以扩展为实际打印功能）
                logger.info("结账成功，销售单号: {}，金额: {}", saleId, total);

                // 清空显示
                updateCartDisplay();
            } else {
                JOptionPane.showMessageDialog(this,
                        "结账失败，请重试", "失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
