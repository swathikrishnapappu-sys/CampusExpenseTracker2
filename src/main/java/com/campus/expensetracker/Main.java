package com.campus.expensetracker;

import com.campus.expensetracker.dao.*;
import com.campus.expensetracker.model.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final StudentDao students = new StudentDao();
    private static final CategoryDao categories = new CategoryDao();
    private static final ExpenseDao expenses = new ExpenseDao();
    private static final BudgetDao budgets = new BudgetDao();

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("       CAMPUS EXPENSE TRACKER");
        System.out.println("==================================");
        try {
            int studentId = loginOrRegister();
            if (studentId == -1) return;
            System.out.println("\nWelcome, " + students.findName(studentId) + "!");
            menu(studentId);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Check MySQL is running, schema is imported, and Database.java credentials are correct.");
        }
    }

    private static int loginOrRegister() throws SQLException {
        while (true) {
            System.out.println("\n1. Register\n2. Login\n0. Exit");
            int choice = readInt("Choose: ");
            if (choice == 0) return -1;
            if (choice == 1) {
                String name = readText("Full name: ");
                String email = readText("Email: ");
                try {
                    int id = students.create(name, email);
                    System.out.println("Registration successful. Your student ID is " + id);
                    return id;
                } catch (SQLException e) {
                    if (e.getErrorCode() == 1062) System.out.println("This email is already registered. Please login.");
                    else throw e;
                }
            } else if (choice == 2) {
                String email = readText("Registered email: ");
                Integer id = students.findIdByEmail(email);
                if (id != null) return id;
                System.out.println("No account found. Register first.");
            } else System.out.println("Invalid choice.");
        }
    }

    private static void menu(int studentId) throws SQLException {
        while (true) {
            System.out.println("\n---------- MAIN MENU ----------");
            System.out.println("1. Add expense");
            System.out.println("2. View all expenses");
            System.out.println("3. Delete expense");
            System.out.println("4. Monthly summary");
            System.out.println("5. Set category budget");
            System.out.println("6. Check category budget");
            System.out.println("0. Logout");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> addExpense(studentId);
                case 2 -> viewExpenses(studentId);
                case 3 -> deleteExpense(studentId);
                case 4 -> monthlySummary(studentId);
                case 5 -> setBudget(studentId);
                case 6 -> checkBudget(studentId);
                case 0 -> { System.out.println("Logged out."); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void addExpense(int studentId) throws SQLException {
        List<Category> list = categories.findAll();
        System.out.println("\nCategories:");
        for (Category c : list) System.out.println(c.id() + ". " + c.name());
        int categoryId = readInt("Category ID: ");
        if (list.stream().noneMatch(c -> c.id() == categoryId)) { System.out.println("Invalid category."); return; }
        BigDecimal amount = readAmount("Amount (INR): ");
        String description = readText("Description: ");
        LocalDate date = readDate("Date (yyyy-mm-dd, blank for today): ", true);
        expenses.add(studentId, categoryId, amount, description, date);
        System.out.println("Expense saved.");
    }

    private static void viewExpenses(int studentId) throws SQLException {
        List<Expense> list = expenses.findByStudent(studentId);
        if (list.isEmpty()) { System.out.println("No expenses recorded."); return; }
        System.out.printf("%-5s %-18s %-12s %-12s %s%n", "ID", "CATEGORY", "AMOUNT", "DATE", "DESCRIPTION");
        for (Expense e : list)
            System.out.printf("%-5d %-18s ₹%-11s %-12s %s%n", e.id(), e.category(), e.amount(), e.expenseDate(), e.description());
    }

    private static void deleteExpense(int studentId) throws SQLException {
        int id = readInt("Expense ID to delete: ");
        System.out.println(expenses.delete(studentId, id) ? "Expense deleted." : "Expense not found for your account.");
    }

    private static void monthlySummary(int studentId) throws SQLException {
        int month = readInt("Month (1-12): ");
        int year = readInt("Year (e.g. 2026): ");
        if (month < 1 || month > 12 || year < 2000 || year > 2100) { System.out.println("Invalid month/year."); return; }
        System.out.println("\nTotal spent: ₹" + expenses.totalForMonth(studentId, month, year));
        Map<String, BigDecimal> totals = expenses.categoryTotals(studentId, month, year);
        if (totals.isEmpty()) System.out.println("No expenses for this month.");
        else totals.forEach((category, total) -> System.out.println(category + ": ₹" + total));
    }

    private static void setBudget(int studentId) throws SQLException {
        List<Category> list = categories.findAll();
        for (Category c : list) System.out.println(c.id() + ". " + c.name());
        int categoryId = readInt("Category ID: ");
        if (list.stream().noneMatch(c -> c.id() == categoryId)) { System.out.println("Invalid category."); return; }
        int month = readInt("Budget month (1-12): ");
        int year = readInt("Budget year: ");
        if (month < 1 || month > 12) { System.out.println("Invalid month."); return; }
        BigDecimal limit = readAmount("Budget limit (INR): ");
        budgets.save(studentId, categoryId, month, year, limit);
        System.out.println("Budget saved/updated.");
    }

    private static void checkBudget(int studentId) throws SQLException {
        List<Category> list = categories.findAll();
        for (Category c : list) System.out.println(c.id() + ". " + c.name());
        int categoryId = readInt("Category ID: ");
        Category category = list.stream().filter(c -> c.id() == categoryId).findFirst().orElse(null);
        if (category == null) { System.out.println("Invalid category."); return; }
        int month = readInt("Month (1-12): ");
        int year = readInt("Year: ");
        if (month < 1 || month > 12) { System.out.println("Invalid month."); return; }
        BigDecimal limit = budgets.findLimit(studentId, categoryId, month, year);
        if (limit == null) { System.out.println("No budget configured for this category/month."); return; }
        BigDecimal spent = expenses.categoryTotals(studentId, month, year).getOrDefault(category.name(), BigDecimal.ZERO);
        BigDecimal remaining = limit.subtract(spent);
        System.out.println("Budget: ₹" + limit + " | Total category spend: ₹" + spent + " | Remaining: ₹" + remaining);
        if (remaining.signum() < 0) System.out.println("WARNING: Budget exceeded by ₹" + remaining.abs());
    }

    private static String readText(String prompt) {
        while (true) { System.out.print(prompt); String s = IN.nextLine().trim(); if (!s.isEmpty()) return s; System.out.println("Cannot be blank."); }
    }
    private static int readInt(String prompt) {
        while (true) { System.out.print(prompt); try { return Integer.parseInt(IN.nextLine().trim()); } catch (NumberFormatException e) { System.out.println("Enter a whole number."); } }
    }
    private static BigDecimal readAmount(String prompt) {
        while (true) { System.out.print(prompt); try { BigDecimal n = new BigDecimal(IN.nextLine().trim()); if (n.signum() > 0) return n; } catch (NumberFormatException ignored) {} System.out.println("Enter a valid amount greater than zero."); }
    }
    private static LocalDate readDate(String prompt, boolean allowToday) {
        while (true) { System.out.print(prompt); String s = IN.nextLine().trim(); if (s.isEmpty() && allowToday) return LocalDate.now(); try { return LocalDate.parse(s); } catch (Exception e) { System.out.println("Use yyyy-mm-dd."); } }
    }
}
