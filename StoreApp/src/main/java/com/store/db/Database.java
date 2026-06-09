package com.store.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public final class Database {

    private static final String URL = "jdbc:sqlite:db/store.db";
    private static boolean initialized = false;

    private Database() {}

    public static synchronized Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public static synchronized void init() {
        if (initialized) return;
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            for (String stmt : loadResource("/schema.sql").split(";")) {
                String t = stmt.trim();
                if (!t.isEmpty()) st.executeUpdate(t);
            }
            boolean empty;
            try (var rs = st.executeQuery("SELECT COUNT(*) FROM Product")) {
                rs.next();
                empty = rs.getInt(1) == 0;
            }
            if (empty) {
                for (String stmt : loadResource("/seed.sql").split(";")) {
                    String t = stmt.trim();
                    if (!t.isEmpty()) st.executeUpdate(t);
                }
            }
            initialized = true;
        } catch (Exception e) {
            throw new RuntimeException("Не удалось инициализировать БД", e);
        }
    }

    private static String loadResource(String path) {
        try (InputStream is = Database.class.getResourceAsStream(path)) {
            if (is == null) throw new RuntimeException("Ресурс не найден: " + path);
            return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
