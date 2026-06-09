package com.store.db;

import com.store.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {

    public User authenticate(String login, String password) throws SQLException {
        String sql = """
            SELECT u.id, u.login, u.full_name, u.role_id, r.name AS role_name
            FROM Users u JOIN Role r ON r.id = u.role_id
            WHERE u.login = ? AND u.password = ?
            """;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("login"),
                        rs.getString("full_name"),
                        rs.getInt("role_id"),
                        rs.getString("role_name")
                    );
                }
                return null;
            }
        }
    }
}
