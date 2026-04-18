package com.example.supermarket.ui;

import com.example.supermarket.model.Product;
import com.example.supermarket.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Vector;

/**
 * 商品管理面板
 * 作用：提供商品信息的增删改查功能界面
 */
public class ProductManagementPanel extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(ProductManagementPanel.class);

    private ProductService productService;

    // 表格组件
    private JTable productTable;
    private DefaultTableModel tableModel;

    // 输入组件
    private JTextField idField;
    private JTextField nameField;
    private JTextField priceField;
    private JTextField stockField;
    private JTextField categoryField;
    private JTextField searchField;

    // 按钮
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton searchButton;
    private JButton refreshButton;

    public ProductManagementPanel() {
        productService = new ProductService();
        initUI();
        loadProductData();
        logger.info("商品管理面板初始化完成");
    }

    /**
     * 初始化界面
     */
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部搜索面板
        JPanel searchPanel = createSearchPanel();
        add(searchPanel, BorderLayout.NORTH);

        // 创建中间表格面板
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // 创建底部输入面板
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.SOUTH);
    }

    /**
     * 创建搜索面板
     */
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("商品搜索"));

        searchField = new JTextField(20);
        searchButton = new JButton("搜索");
        refreshButton = new JButton("刷新全部");

        panel.add(new JLabel("关键词:"));
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(refreshButton);

        // 绑定事件
        searchButton.addActionListener(e -> searchProducts());
        refreshButton.addActionListener(e -> loadProductData());
        searchField.addActionListener(e -> searchProducts());

        return panel;
    }

    /**
     * 创建表格面板
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("商品列表"));

        // 创建表格模型（不可编辑）
        String[] columnNames = {"商品编号", "商品名称", "单价", "库存", "类别"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        productTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        productTable.setRowHeight(25);

        // 添加选择监听器
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow >= 0) {
                    fillInputFields(selectedRow);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(productTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建输入面板
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("商品信息维护"));

        // 输入字段面板
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 6, 10, 10));

        idField = new JTextField(10);
        nameField = new JTextField(10);
        priceField = new JTextField(10);
        stockField = new JTextField(10);
        categoryField = new JTextField(10);

        fieldsPanel.add(new JLabel("商品编号:"));
        fieldsPanel.add(idField);
        fieldsPanel.add(new JLabel("商品名称:"));
        fieldsPanel.add(nameField);
        fieldsPanel.add(new JLabel("单价:"));
        fieldsPanel.add(priceField);
        fieldsPanel.add(new JLabel("库存:"));
        fieldsPanel.add(stockField);
        fieldsPanel.add(new JLabel("类别:"));
        fieldsPanel.add(categoryField);
        fieldsPanel.add(new JLabel(""));  // 占位
        fieldsPanel.add(new JLabel(""));  // 占位

        panel.add(fieldsPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        addButton = new JButton("添加");
        updateButton = new JButton("修改");
        deleteButton = new JButton("删除");
        clearButton = new JButton("清空");

        // 设置按钮样式
//        addButton.setBackground(new Color(40, 167, 69));
//        addButton.setForeground(Color.WHITE);
//        updateButton.setBackground(new Color(0, 123, 255));
//        updateButton.setForeground(Color.WHITE);
//        deleteButton.setBackground(new Color(220, 53, 69));
//        deleteButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 绑定事件
        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearInputFields());

        return panel;
    }

    /**
     * 加载商品数据到表格
     */
    private void loadProductData() {
        tableModel.setRowCount(0);  // 清空表格

        List<Product> products = productService.getAllProducts();
        for (Product product : products) {
            Vector<Object> row = new Vector<>();
            row.add(product.getProductId());
            row.add(product.getProductName());
            row.add(product.getPrice());
            row.add(product.getStock());
            row.add(product.getCategory());
            tableModel.addRow(row);
        }

        logger.info("加载商品数据完成，共 {} 条记录", products.size());
    }

    /**
     * 搜索商品
     */
    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadProductData();
            return;
        }

        tableModel.setRowCount(0);
        List<Product> products = productService.searchProducts(keyword);

        for (Product product : products) {
            Vector<Object> row = new Vector<>();
            row.add(product.getProductId());
            row.add(product.getProductName());
            row.add(product.getPrice());
            row.add(product.getStock());
            row.add(product.getCategory());
            tableModel.addRow(row);
        }

        logger.info("搜索商品完成，关键词: {}，找到 {} 条记录", keyword, products.size());
    }

    /**
     * 填充输入字段（当选择表格行时）
     */
    private void fillInputFields(int row) {
        idField.setText((String) tableModel.getValueAt(row, 0));
        nameField.setText((String) tableModel.getValueAt(row, 1));
        priceField.setText(tableModel.getValueAt(row, 2).toString());
        stockField.setText(tableModel.getValueAt(row, 3).toString());
        categoryField.setText((String) tableModel.getValueAt(row, 4));

        // 商品编号不可编辑（用于修改和删除）
        idField.setEditable(false);
    }

    /**
     * 清空输入字段
     */
    private void clearInputFields() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        categoryField.setText("");

        idField.setEditable(true);
        productTable.clearSelection();

        idField.requestFocusInWindow();
    }

    /**
     * 添加商品
     */
    private void addProduct() {
        try {
            Product product = createProductFromFields();
            if (product == null) return;

            boolean success = productService.addProduct(product);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "商品添加成功！", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                clearInputFields();
                loadProductData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "商品添加失败，请检查商品ID是否已存在", "失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            logger.error("添加商品时发生错误", e);
            JOptionPane.showMessageDialog(this,
                    "添加商品时发生错误: " + e.getMessage(), "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 修改商品
     */
    private void updateProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "请先选择要修改的商品", "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Product product = createProductFromFields();
            if (product == null) return;

            boolean success = productService.updateProduct(product);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "商品修改成功！", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                clearInputFields();
                loadProductData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "商品修改失败", "失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            logger.error("修改商品时发生错误", e);
            JOptionPane.showMessageDialog(this,
                    "修改商品时发生错误: " + e.getMessage(), "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 删除商品
     */
    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "请先选择要删除的商品", "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String productId = (String) tableModel.getValueAt(selectedRow, 0);
        String productName = (String) tableModel.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除商品 " + productName + " (" + productId + ") 吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            boolean success = productService.deleteProduct(productId);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "商品删除成功！", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                clearInputFields();
                loadProductData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "商品删除失败", "失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 从输入字段创建Product对象
     */
    private Product createProductFromFields() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String stockStr = stockField.getText().trim();
        String category = categoryField.getText().trim();

        // 验证输入
        if (id.isEmpty() || name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "请填写完整的商品信息（编号、名称、单价、库存为必填项）", "输入错误",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        try {
            BigDecimal price = new BigDecimal(priceStr);
            int stock = Integer.parseInt(stockStr);

            Product product = new Product();
            product.setProductId(id);
            product.setProductName(name);
            product.setPrice(price);
            product.setStock(stock);
            product.setCategory(category.isEmpty() ? "未分类" : category);

            return product;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "单价或库存格式不正确", "输入错误",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
