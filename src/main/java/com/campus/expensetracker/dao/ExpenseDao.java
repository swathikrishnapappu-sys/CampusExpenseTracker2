
package com.campus.expensetracker.dao;

import com.campus.expensetracker.Database;
import com.campus.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpenseDao {

    // 1. Add a new expense
    public void add(int studentId, int categoryId,
                    BigDecimal amount, String description,
                    LocalDate date) throws SQLException {

        String sql = "INSERT INTO expenses " +
                "(student_id, category_id, amount, description, expense_date) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, categoryId);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);

            // Explicitly use java.sql.Date
            ps.setDate(5, java.sql.Date.valueOf(date));

            ps.executeUpdate();
        }
    }

    // 2. Find all expenses for a student
    public List<Expense> findByStudent(int studentId)
            throws SQLException {

        String sql = "SELECT e.expense_id, e.student_id, " +
                "c.category_name, e.amount, e.description, e.expense_date " +
                "FROM expenses e " +
                "JOIN categories c ON c.category_id = e.category_id " +
                "WHERE e.student_id = ? " +
                "ORDER BY e.expense_date DESC, e.expense_id DESC";

        List<Expense> list = new ArrayList<>();

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Expense expense = new Expense(
                            rs.getInt("expense_id"),
                            rs.getInt("student_id"),
                            rs.getString("category_name"),
                            rs.getBigDecimal("amount"),
                            rs.getString("description"),
                            rs.getDate("expense_date").toLocalDate()
                    );

                    list.add(expense);
                }
            }
        }

        return list;
    }

    // 3. Delete an expense
    public boolean delete(int studentId, int expenseId)
            throws SQLException {

        String sql = "DELETE FROM expenses " +
                "WHERE student_id = ? AND expense_id = ?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, expenseId);

            return ps.executeUpdate() == 1;
        }
    }

    // 4. Calculate total expenses for a month
    public BigDecimal totalForMonth(int studentId,
                                    int month, int year)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) " +
                "FROM expenses " +
                "WHERE student_id = ? " +
                "AND MONTH(expense_date) = ? " +
                "AND YEAR(expense_date) = ?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, month);
            ps.setInt(3, year);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }

    // 5. Calculate category-wise expenses
    public Map<String, BigDecimal> categoryTotals(
            int studentId, int month, int year)
            throws SQLException {

        String sql = "SELECT c.category_name, SUM(e.amount) " +
                "FROM expenses e " +
                "JOIN categories c ON c.category_id = e.category_id " +
                "WHERE e.student_id = ? " +
                "AND MONTH(e.expense_date) = ? " +
                "AND YEAR(e.expense_date) = ? " +
                "GROUP BY c.category_name " +
                "ORDER BY SUM(e.amount) DESC";

        Map<String, BigDecimal> result = new LinkedHashMap<>();

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, month);
            ps.setInt(3, year);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    result.put(
                            rs.getString(1),
                            rs.getBigDecimal(2)
                    );
                }
            }
        }

        return result;
    }
}
