package com.store.db;

import com.store.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private static final String SELECT_BASE = """
        SELECT p.id, p.name, p.description,
               p.category_id,     c.name AS category_name,
               p.manufacturer_id, m.name AS manufacturer_name,
               p.supplier_id,     s.name AS supplier_name,
               p.unit_id,         u.name AS unit_name,
               p.price, p.stock_qty, p.discount, p.image_path
        FROM Product p
        JOIN Category     c ON c.id = p.category_id
        JOIN Manufacturer m ON m.id = p.manufacturer_id
        JOIN Supplier     s ON s.id = p.supplier_id
        JOIN Unit         u ON u.id = p.unit_id
        """;

    public List<Product> findAll() throws SQLException {
        List<Product> out = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT_BASE + " ORDER BY p.id")) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    public int insert(Product p) throws SQLException {
        String sql = """
            INSERT INTO Product (name, description, category_id, manufacturer_id, supplier_id, unit_id, price, stock_qty, discount, image_path)
            VALUES (?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindForWrite(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void update(Product p) throws SQLException {
        String sql = """
            UPDATE Product SET name=?, description=?, category_id=?, manufacturer_id=?, supplier_id=?, unit_id=?,
                   price=?, stock_qty=?, discount=?, image_path=?
            WHERE id=?
            """;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindForWrite(ps, p);
            ps.setInt(11, p.getId());
            ps.executeUpdate();
        }
    }

    private void bindForWrite(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getDescription());
        ps.setInt(3, p.getCategoryId());
        ps.setInt(4, p.getManufacturerId());
        ps.setInt(5, p.getSupplierId());
        ps.setInt(6, p.getUnitId());
        ps.setDouble(7, p.getPrice());
        ps.setInt(8, p.getStockQty());
        ps.setInt(9, p.getDiscount());
        if (p.getImagePath() == null) ps.setNull(10, java.sql.Types.VARCHAR);
        else ps.setString(10, p.getImagePath());
    }

    public boolean isUsedInOrders(int productId) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM OrderItem WHERE product_id = ? LIMIT 1")) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Product WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int nextId() throws SQLException {
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(id),0)+1 FROM Product")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setManufacturerId(rs.getInt("manufacturer_id"));
        p.setManufacturerName(rs.getString("manufacturer_name"));
        p.setSupplierId(rs.getInt("supplier_id"));
        p.setSupplierName(rs.getString("supplier_name"));
        p.setUnitId(rs.getInt("unit_id"));
        p.setUnitName(rs.getString("unit_name"));
        p.setPrice(rs.getDouble("price"));
        p.setStockQty(rs.getInt("stock_qty"));
        p.setDiscount(rs.getInt("discount"));
        p.setImagePath(rs.getString("image_path"));
        return p;
    }
}
