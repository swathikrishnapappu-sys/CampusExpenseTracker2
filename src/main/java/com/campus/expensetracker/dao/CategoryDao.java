package com.campus.expensetracker.dao;

import com.campus.expensetracker.Database;
import com.campus.expensetracker.model.Category;
import java.sql.*;
import java.util.*;

public class CategoryDao {
    public List<Category> findAll() throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT category_id,category_name FROM categories ORDER BY category_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Category(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }
}
