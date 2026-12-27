package com.campus.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Expense(int id, int studentId, String category, BigDecimal amount,
                      String description, LocalDate expenseDate) {}
