import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class SupermarketSystem extends JFrame {

    // Data models
    private final ArrayList<Product> products = new ArrayList<>();

    // Layout
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Product tab components
    private DefaultTableModel productModel;
    private JTable productTable;
    private JTable productTableBilling;
    private JTextField txtProdName, txtCategory, txtPrice, txtStock;

    // Billing tab components
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JTextField txtCartQty;
    private JLabel lblGrandTotal;
    private TableRowSorter<DefaultTableModel> productSorterBilling;

    // Bill history components
    private DefaultTableModel billModel;
    private JTable billTable;
    private int billCounter = 1;

    // Cute color palette
    private static final Color PRIMARY       = new Color(255, 153, 204);   // pastel pink
    private static final Color PRIMARY_DARK  = new Color(255, 102, 178);
    private static final Color ACCENT        = new Color(144, 238, 144);   // light green
    private static final Color DANGER        = new Color(255, 102, 102);   // soft red;
    private static final Color BG_LIGHT      = new Color(255, 249, 252);   // very light pink
    private static final Color CARD_BG       = new Color(255, 255, 255, 240);

    public SupermarketSystem() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}

        setTitle("🧺 My Supermarket Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "login");
        mainPanel.add(createDashboardPanel(), "dashboard");

        add(mainPanel);
        cardLayout.show(mainPanel, "login");
        setVisible(true);
    }

    // ---------------- LOGIN PANEL ----------------
    private JPanel createLoginPanel() {
        GradientPanel panel = new GradientPanel(
                new Color(255, 183, 197),   // pastel pink
                new Color(255, 255, 204)    // pastel yellow
        );
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(460, 320));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 200, 220), 2, true),
                new EmptyBorder(20, 25, 20, 25)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("🍭 My Supermarket Management System", SwingConstants.CENTER);
        lblTitle.setFont(makeCuteFont(20, Font.BOLD));
        lblTitle.setForeground(PRIMARY_DARK);

        JLabel lblSubtitle = new JLabel("Staff Login", SwingConstants.CENTER);
        lblSubtitle.setFont(makeCuteFont(14, Font.PLAIN));
        lblSubtitle.setForeground(new Color(120, 120, 120));

        JLabel lblUser = new JLabel("Username:");
        JLabel lblPass = new JLabel("Password:");
        lblUser.setFont(makeCuteFont(13, Font.PLAIN));
        lblPass.setFont(makeCuteFont(13, Font.PLAIN));

        JTextField txtUser = new JTextField(15);
        JPasswordField txtPass = new JPasswordField(15);

        JButton btnLogin = new JButton("Enter Store 🧺");
        styleButtonPrimary(btnLogin);

        btnLogin.addActionListener(e -> {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());

            if (user.equals("admin") && pass.equals("1234")) {
                JOptionPane.showMessageDialog(this, "Welcome to My Supermarket!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
                cardLayout.show(mainPanel, "dashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Wrong username or password.", "Oops!", JOptionPane.ERROR_MESSAGE);
            }
        });

        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        card.add(lblTitle, c);

        c.gridy++;
        card.add(lblSubtitle, c);

        c.gridwidth = 1; c.gridy++;
        c.gridx = 0; card.add(lblUser, c);
        c.gridx = 1; card.add(txtUser, c);

        c.gridy++; c.gridx = 0; card.add(lblPass, c);
        c.gridx = 1; card.add(txtPass, c);

        c.gridy++; c.gridx = 0; c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        card.add(btnLogin, c);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(card, gbc);

        return panel;
    }

    // ---------------- DASHBOARD ----------------
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        GradientPanel header = new GradientPanel(PRIMARY_DARK, PRIMARY);
        header.setPreferredSize(new Dimension(0, 80));
        header.setLayout(new BorderLayout());

        JLabel title = new JLabel("🧺 My Supermarket Dashboard", SwingConstants.LEFT);
        title.setBorder(new EmptyBorder(10, 25, 0, 10));
        title.setFont(makeCuteFont(24, Font.BOLD));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage products, bill customers, and track all your past bills 🧸", SwingConstants.LEFT);
        subtitle.setBorder(new EmptyBorder(0, 27, 10, 10));
        subtitle.setFont(makeCuteFont(13, Font.PLAIN));
        subtitle.setForeground(new Color(255, 240, 250));

        JPanel headerText = new JPanel(new GridLayout(2, 1));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(subtitle);

        header.add(headerText, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📦 Products", createProductPanel());
        tabs.addTab("🧾 Billing", createBillingPanel());
        tabs.addTab("🧸 Bill History", createBillHistoryPanel());
        tabs.setFont(makeCuteFont(14, Font.PLAIN));
        tabs.setBackground(BG_LIGHT);
        tabs.setBorder(new EmptyBorder(5, 5, 5, 5));

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);

        return panel;
    }

    // ---------------- PRODUCTS TAB ----------------
    private JPanel createProductPanel() {
        JPanel bg = new JPanel(new BorderLayout(10, 10));
        bg.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bg.setBackground(BG_LIGHT);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 200, 220), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        productModel = new DefaultTableModel(
                new Object[]{"Name", "Category", "Price", "Stock"}, 0
        );
        productTable = new JTable(productModel);
        styleTable(productTable);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(new Color(255, 245, 252));
        formCard.setBorder(new CompoundBorder(
            new LineBorder(new Color(255, 210, 230), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        txtProdName = new JTextField();
        txtCategory = new JTextField();
        txtPrice = new JTextField();
        txtStock = new JTextField();

        JLabel lblFormTitle = new JLabel("🧃 Add / Manage Products");
        lblFormTitle.setFont(makeCuteFont(16, Font.BOLD));
        lblFormTitle.setForeground(PRIMARY_DARK);

        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        formCard.add(lblFormTitle, c);

        c.gridwidth = 1; c.gridy++;
        c.gridx = 0; formCard.add(new JLabel("Product Name:"), c);
        c.gridx = 1; formCard.add(txtProdName, c);

        c.gridy++; c.gridx = 0; formCard.add(new JLabel("Category:"), c);
        c.gridx = 1; formCard.add(txtCategory, c);

        c.gridy++; c.gridx = 0; formCard.add(new JLabel("Price:"), c);
        c.gridx = 1; formCard.add(txtPrice, c);

        c.gridy++; c.gridx = 0; formCard.add(new JLabel("Stock:"), c);
        c.gridx = 1; formCard.add(txtStock, c);

        JButton btnAdd = new JButton("Add Product 🍬");
        JButton btnDelete = new JButton("Delete Selected ❌");

        styleButtonPrimary(btnAdd);
        styleButtonDanger(btnDelete);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);

        c.gridy++; c.gridx = 0; c.gridwidth = 2;
        formCard.add(btnPanel, c);

        btnAdd.addActionListener(e -> addProduct());
        btnDelete.addActionListener(e -> deleteProduct());

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        bg.add(panel, BorderLayout.CENTER);
        return bg;
    }

    private void addProduct() {
        String name = txtProdName.getText().trim();
        String category = txtCategory.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String stockStr = txtStock.getText().trim();

        if (name.isEmpty() || category.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Hmm...", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            Product p = new Product(name, category, price, stock);
            products.add(p);
            productModel.addRow(new Object[]{name, category, price, stock});

            txtProdName.setText("");
            txtCategory.setText("");
            txtPrice.setText("");
            txtStock.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price must be a number and Stock must be an integer.", "Oops!", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        int viewRow = productTable.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = productTable.convertRowIndexToModel(viewRow);
            products.remove(modelRow);
            productModel.removeRow(modelRow);
        } else {
            JOptionPane.showMessageDialog(this, "Select a product to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------------- BILLING TAB ----------------
    private JPanel createBillingPanel() {
        JPanel bg = new JPanel(new BorderLayout(10, 10));
        bg.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bg.setBackground(BG_LIGHT);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 200, 220), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // LEFT: Products with search
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(new TitledBorder(
                new LineBorder(new Color(255, 210, 230), 1, true),
                "Products 🧺",
                TitledBorder.LEFT, TitledBorder.TOP,
                makeCuteFont(13, Font.BOLD),
                PRIMARY_DARK
        ));

        productTableBilling = new JTable(productModel);
        styleTable(productTableBilling);

        productSorterBilling = new TableRowSorter<>(productModel);
        productTableBilling.setRowSorter(productSorterBilling);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        searchPanel.setOpaque(false);
        JLabel lblSearch = new JLabel("Find Product: ");
        JTextField txtSearch = new JTextField(18);
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            private void applyFilter() {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    productSorterBilling.setRowFilter(null);
                } else {
                    productSorterBilling.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        leftPanel.add(searchPanel, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(productTableBilling), BorderLayout.CENTER);

        // RIGHT: Cart
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new TitledBorder(
                new LineBorder(new Color(255, 210, 230), 1, true),
                "Cart 🧾",
                TitledBorder.LEFT, TitledBorder.TOP,
                makeCuteFont(13, Font.BOLD),
                PRIMARY_DARK
        ));

        cartModel = new DefaultTableModel(
                new Object[]{"Product", "Price", "Quantity", "Total"}, 0
        );
        cartTable = new JTable(cartModel);
        styleTable(cartTable);

        JPanel cartTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        cartTop.setOpaque(false);
        cartTop.add(new JLabel("Quantity:"));
        txtCartQty = new JTextField(5);
        cartTop.add(txtCartQty);

        JButton btnAddToCart = new JButton("Add to Cart ➕");
        styleButtonAccent(btnAddToCart);
        cartTop.add(btnAddToCart);

        btnAddToCart.addActionListener(e -> addToCart());

        JPanel cartBottom = new JPanel(new BorderLayout());
        cartBottom.setOpaque(false);

        lblGrandTotal = new JLabel("Grand Total: 0.0");
        lblGrandTotal.setFont(makeCuteFont(16, Font.BOLD));
        lblGrandTotal.setBorder(new EmptyBorder(5, 5, 5, 5));

        JButton btnRemoveItem = new JButton("Remove Selected ❌");
        JButton btnCheckout = new JButton("Checkout & Save Bill 💾");

        styleButtonDanger(btnRemoveItem);
        styleButtonPrimary(btnCheckout);

        JPanel cartBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        cartBtnPanel.setOpaque(false);
        cartBtnPanel.add(btnRemoveItem);
        cartBtnPanel.add(btnCheckout);

        btnRemoveItem.addActionListener(e -> removeCartItem());
        btnCheckout.addActionListener(e -> checkout());

        cartBottom.add(lblGrandTotal, BorderLayout.WEST);
        cartBottom.add(cartBtnPanel, BorderLayout.EAST);

        rightPanel.add(cartTop, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        rightPanel.add(cartBottom, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(480);

        panel.add(splitPane, BorderLayout.CENTER);
        bg.add(panel, BorderLayout.CENTER);

        return bg;
    }

    private void addToCart() {
        int viewRow = productTableBilling.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a product from the products list.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String qtyStr = txtCartQty.getText().trim();
        if (qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter quantity.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive.", "Oops!", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int modelRow = productTableBilling.convertRowIndexToModel(viewRow);
            Product p = products.get(modelRow);

            if (qty > p.stock) {
                JOptionPane.showMessageDialog(this, "Not enough stock available.", "Oh no!", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double lineTotal = p.price * qty;
            cartModel.addRow(new Object[]{p.name, p.price, qty, lineTotal});
            updateGrandTotal();

            txtCartQty.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer.", "Oops!", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeCartItem() {
        int row = cartTable.getSelectedRow();
        if (row >= 0) {
            cartModel.removeRow(row);
            updateGrandTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Select an item to remove.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateGrandTotal() {
        double total = 0.0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            double lineTotal = (double) cartModel.getValueAt(i, 3);
            total += lineTotal;
        }
        lblGrandTotal.setText("Grand Total: " + total);
    }

    // ---------------- BILL HISTORY TAB ----------------
    private JPanel createBillHistoryPanel() {
        JPanel bg = new JPanel(new BorderLayout(10, 10));
        bg.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bg.setBackground(BG_LIGHT);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 200, 220), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lbl = new JLabel("🧸 Saved Bills (Stay here until you delete!)", SwingConstants.LEFT);
        lbl.setFont(makeCuteFont(16, Font.BOLD));
        lbl.setBorder(new EmptyBorder(0, 5, 5, 5));
        lbl.setForeground(PRIMARY_DARK);

        billModel = new DefaultTableModel(
                new Object[]{"Bill No", "Date & Time", "Items Count", "Total Amount"}, 0
        );
        billTable = new JTable(billModel);
        styleTable(billTable);

        JButton btnDeleteBill = new JButton("Delete Selected Bill ❌");
        JButton btnClearAll = new JButton("Clear All Bills 🗑️");

        styleButtonDanger(btnDeleteBill);
        styleButtonAccent(btnClearAll);

        btnDeleteBill.addActionListener(e -> deleteSelectedBill());
        btnClearAll.addActionListener(e -> clearAllBills());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        btnPanel.setOpaque(false);
        btnPanel.add(btnDeleteBill);
        btnPanel.add(btnClearAll);

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(new JScrollPane(billTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        bg.add(panel, BorderLayout.CENTER);
        return bg;
    }

    private void deleteSelectedBill() {
        int row = billTable.getSelectedRow();
        if (row >= 0) {
            billModel.removeRow(row);
        } else {
            JOptionPane.showMessageDialog(this, "Select a bill to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearAllBills() {
        if (billModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No bills to clear.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete all saved bills?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            billModel.setRowCount(0);
        }
    }

    private void checkout() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Update stock
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String prodName = (String) cartModel.getValueAt(i, 0);
            int qty = (int) cartModel.getValueAt(i, 2);

            for (int j = 0; j < products.size(); j++) {
                Product p = products.get(j);
                if (p.name.equals(prodName)) {
                    p.stock -= qty;
                    productModel.setValueAt(p.stock, j, 3);
                    break;
                }
            }
        }

        String totalStr = lblGrandTotal.getText().replace("Grand Total: ", "");
        double total = 0.0;
        try {
            total = Double.parseDouble(totalStr);
        } catch (NumberFormatException ignored) {}

        int itemsCount = cartModel.getRowCount();
        String billNo = "BILL-" + billCounter++;
        String dateTime = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());

        billModel.addRow(new Object[]{billNo, dateTime, itemsCount + " items", total});

        JOptionPane.showMessageDialog(this,
                "Checkout successful!\n\nBill No: " + billNo +
                        "\nItems: " + itemsCount +
                        "\nTotal: " + total,
                "Yay! 🎉",
                JOptionPane.INFORMATION_MESSAGE);

        cartModel.setRowCount(0);
        updateGrandTotal();
    }

    // ---------------- STYLE HELPERS ----------------
    private Font makeCuteFont(int size, int style) {
        String[] preferred = {"Comic Sans MS", "Comic Sans", "Segoe UI", "SansSerif"};
        for (String name : preferred) {
            Font f = new Font(name, style, size);
            if (f != null) return f;
        }
        return new Font("SansSerif", style, size);
    }

    private void styleButtonBase(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(makeCuteFont(13, Font.BOLD));
        b.setBorder(new CompoundBorder(
                new LineBorder(bg.darker(), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleButtonPrimary(JButton b) { styleButtonBase(b, PRIMARY); }
    private void styleButtonAccent(JButton b)  { styleButtonBase(b, ACCENT); }
    private void styleButtonDanger(JButton b)  { styleButtonBase(b, DANGER); }

    private void styleTable(JTable table) {
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(255, 230, 240));
        table.setSelectionBackground(new Color(255, 235, 245));
        table.setSelectionForeground(Color.BLACK);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFont(makeCuteFont(12, Font.PLAIN));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(255, 230, 240));
        header.setForeground(new Color(80, 60, 70));
        header.setFont(makeCuteFont(13, Font.BOLD));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);
    }

    // ---------------- INNER CLASSES ----------------
    static class Product {
        String name;
        String category;
        double price;
        int stock;

        Product(String n, String c, double p, int s) {
            name = n;
            category = c;
            price = p;
            stock = s;
        }
    }

    static class GradientPanel extends JPanel {
        private final Color start;
        private final Color end;

        GradientPanel(Color start, Color end) {
            this.start = start;
            this.end = end;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, start, w, h, end);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    // ---------------- MAIN ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(SupermarketSystem::new);
    }
}
