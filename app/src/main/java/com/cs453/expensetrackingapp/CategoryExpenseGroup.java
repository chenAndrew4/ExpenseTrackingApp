package com.cs453.expensetrackingapp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class CategoryExpenseGroup {
    private Category category;
    private List<Expense> expenses;

    public CategoryExpenseGroup(Category category, List<Expense> expenses) {
        this.category = category;
        this.expenses = expenses;
    }

    public Category getCategory() {
        return category;
    }

    public List<Expense> getExpenses() {
        return expenses;
    }

    public BigDecimal getTotalExpense() {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            total = total.add(expense.getCost());
        }
        return total;
    }

    public BigDecimal getAverageExpense() {
        BigDecimal total = getTotalExpense();
        return total.divide(BigDecimal.valueOf(expenses.size()), 2, RoundingMode.HALF_UP);
    }
}
