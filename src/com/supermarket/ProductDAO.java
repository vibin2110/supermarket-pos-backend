package com.supermarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProductDAO {

    // GET PRODUCT
    public static Product getProductByBarcode(String barcode) {

        try {
            Connection conn = DBConnection.getConnection();

            String sql = "SELECT * FROM products WHERE barcode=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, barcode);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Product(
                        rs.getString("barcode"),
                        rs.getString("name"),
                        rs.getDouble("price")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // STEP 4 → REDUCE STOCK
    public static void reduceStock(String barcode) {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "UPDATE products SET quantity = quantity - 1 WHERE barcode = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, barcode);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // STEP 5 → INSERT SALE
    public static void insertSale(String barcode) {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO sales(barcode, quantity) VALUES (?,1)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, barcode);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
