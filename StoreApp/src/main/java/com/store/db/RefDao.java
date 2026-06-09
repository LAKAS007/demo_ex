package com.store.db;

import com.store.model.Ref;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RefDao {

    public List<Ref> categories()    { return load("Category"); }
    public List<Ref> manufacturers() { return load("Manufacturer"); }
    public List<Ref> suppliers()     { return load("Supplier"); }
    public List<Ref> units()         { return load("Unit"); }

    private List<Ref> load(String table) {
        List<Ref> out = new ArrayList<>();
        String sql = "SELECT id, name FROM " + table + " ORDER BY name";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                out.add(new Ref(rs.getInt(1), rs.getString(2)));
            }
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить " + table, e);
        }
        return out;
    }
}
