package com.store.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public static class OrderRow {
        public final int id;
        public final String userName;
        public final String createdAt;
        public final String status;
        public final int itemsCount;
        public OrderRow(int id, String userName, String createdAt, String status, int itemsCount) {
            this.id = id;
            this.userName = userName;
            this.createdAt = createdAt;
            this.status = status;
            this.itemsCount = itemsCount;
        }
        public int getId() { return id; }
        public String getUserName() { return userName; }
        public String getCreatedAt() { return createdAt; }
        public String getStatus() { return status; }
        public int getItemsCount() { return itemsCount; }
    }

    public List<OrderRow> findAll() {
        String sql = """
            SELECT o.id, u.full_name, o.created_at, o.status,
                   COALESCE(SUM(oi.quantity),0) AS qty
            FROM Orders o
            JOIN Users u ON u.id = o.user_id
            LEFT JOIN OrderItem oi ON oi.order_id = o.id
            GROUP BY o.id
            ORDER BY o.id DESC
            """;
        List<OrderRow> out = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                out.add(new OrderRow(rs.getInt(1), rs.getString(2),
                                      rs.getString(3), rs.getString(4), rs.getInt(5)));
            }
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить заказы", e);
        }
        return out;
    }
}
