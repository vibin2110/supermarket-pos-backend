package com.supermarket;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BillingUI extends JFrame {

    private JTextField barcodeField;
    private JTable table;
    private DefaultTableModel model;

    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel grandTotalLabel;

    private double subtotal = 0;

    public BillingUI() {

        setTitle("Supermarket Enterprise POS");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    // ================= TOP BAR =================
    private JPanel createTopBar() {

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(21, 101, 192));
        topBar.setPreferredSize(new Dimension(100, 60));

        JLabel title = new JLabel("  SUPERMARKET POS SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        topBar.add(title, BorderLayout.WEST);

        return topBar;
    }

    // ================= MAIN PANEL =================
    private JPanel createMainPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(new Color(244, 246, 248));

        mainPanel.add(createScanSection(), BorderLayout.NORTH);
        mainPanel.add(createTableSection(), BorderLayout.CENTER);
        mainPanel.add(createSummarySection(), BorderLayout.SOUTH);

        return mainPanel;
    }

    // ================= SCAN SECTION =================
    private JPanel createScanSection() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel label = new JLabel("Scan Barcode:");
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));

        barcodeField = new JTextField(25);
        barcodeField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton addButton = createButton("ADD ITEM", new Color(0, 191, 165));
        JButton clearButton = createButton("CLEAR", new Color(229, 57, 53));

        panel.add(label);
        panel.add(barcodeField);
        panel.add(addButton);
        panel.add(clearButton);

        addButton.addActionListener(e -> addItem());
        barcodeField.addActionListener(e -> addItem());
        clearButton.addActionListener(e -> clearBill());

        return panel;
    }

    // ================= TABLE =================
    private JScrollPane createTableSection() {

        String[] columns = {"Product", "Qty", "Price (₹)", "Total (₹)"};

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(21, 101, 192));
        table.getTableHeader().setForeground(Color.WHITE);

        return new JScrollPane(table);
    }

    // ================= SUMMARY =================
    private JPanel createSummarySection() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel summary = new JPanel(new GridLayout(3, 1));
        summary.setOpaque(false);

        subtotalLabel = new JLabel("Subtotal: ₹ 0.00");
        taxLabel = new JLabel("Tax (5%): ₹ 0.00");
        grandTotalLabel = new JLabel("GRAND TOTAL: ₹ 0.00");

        grandTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        grandTotalLabel.setForeground(new Color(0, 150, 136));

        summary.add(subtotalLabel);
        summary.add(taxLabel);
        summary.add(grandTotalLabel);

        panel.add(summary, BorderLayout.WEST);

        JButton payButton = createButton("PAY NOW", new Color(63, 81, 181));
        panel.add(payButton, BorderLayout.EAST);

        return panel;
    }

    // ================= ADD ITEM (REAL DB) =================
    private void addItem() {

        String barcode = barcodeField.getText().trim();
        if (barcode.isEmpty()) return;

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/supermarket_db",
                "root",
                "MyNewPass")) {

            PreparedStatement ps =
                    con.prepareStatement("SELECT name, price FROM products WHERE barcode=?");

            ps.setString(1, barcode);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String productName = rs.getString("name");
                double price = rs.getDouble("price");

                boolean found = false;

                for (int i = 0; i < model.getRowCount(); i++) {

                    if (model.getValueAt(i, 0).equals(productName)) {

                        int qty = (int) model.getValueAt(i, 1);
                        qty++;

                        model.setValueAt(qty, i, 1);
                        model.setValueAt(qty * price, i, 3);

                        found = true;
                        break;
                    }
                }

                if (!found) {
                    model.addRow(new Object[]{productName, 1, price, price});
                }

                updateTotals();

            } else {
                JOptionPane.showMessageDialog(this, "Product Not Found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        barcodeField.setText("");
    }

    // ================= UPDATE TOTALS =================
    private void updateTotals() {

        subtotal = 0;

        for (int i = 0; i < model.getRowCount(); i++) {
            subtotal += (double) model.getValueAt(i, 3);
        }

        double tax = subtotal * 0.05;
        double total = subtotal + tax;

        subtotalLabel.setText("Subtotal: ₹ " + String.format("%.2f", subtotal));
        taxLabel.setText("Tax (5%): ₹ " + String.format("%.2f", tax));
        grandTotalLabel.setText("GRAND TOTAL: ₹ " + String.format("%.2f", total));
    }

    // ================= CLEAR =================
    private void clearBill() {

        model.setRowCount(0);
        subtotal = 0;

        subtotalLabel.setText("Subtotal: ₹ 0.00");
        taxLabel.setText("Tax (5%): ₹ 0.00");
        grandTotalLabel.setText("GRAND TOTAL: ₹ 0.00");
    }

    // ================= BUTTON STYLE =================
    private JButton createButton(String text, Color color) {

        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 40));

        return btn;
    }

    public static void main(String[] args) {

        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new BillingUI().setVisible(true));
    }
}