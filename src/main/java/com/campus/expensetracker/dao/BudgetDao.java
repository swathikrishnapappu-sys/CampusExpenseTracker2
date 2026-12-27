package com.campus.expensetracker.dao;

import com.campus.expensetracker.Database;
import java.math.BigDecimal;
import java.sql.*;

public class BudgetDao {
    public void save(int studentId, int categoryId, int month, int year, BigDecimal limit) throws SQLException {
        String sql = "INSERT INTO budgets(student_id,category_id,budget_month,budget_year,limit_amount) VALUES(?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE limit_amount=VALUES(limit_amount)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, categoryId); ps.setInt(3, month); ps.setInt(4, year);
            ps.setBigDecimal(5, limit); ps.executeUpdate();
        }
    }

    public BigDecimal findLimit(int studentId, int categoryId, int month, int year) throws SQLException {
        String sql = "SELECT limit_amount FROM budgets WHERE student_id=? AND category_id=? AND budget_month=? AND budget_year=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, categoryId); ps.setInt(3, month); ps.setInt(4, year);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getBigDecimal(1) : null; }
        }
    }
}
