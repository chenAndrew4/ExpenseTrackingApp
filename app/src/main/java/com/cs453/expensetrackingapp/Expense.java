package com.cs453.expensetrackingapp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Expense {
    private LocalDate expenseDate;    // Used for grouping by day, month, year
    private String expenseName;
    private Category category;
    private BigDecimal cost;
    private String reason;
    private String notes;

    public Expense(LocalDate expenseDate, String expenseName, Category category, BigDecimal cost, String reason, String notes) {
        this.expenseDate = expenseDate;
        this.expenseName = expenseName;
        this.category = category;
        this.cost = cost;
        this.reason = reason;
        this.notes = notes;
    }

    // Getters and Setters
    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getExpenseName() {
        return expenseName;
    }

    public void setExpenseName(String expenseName) {
        this.expenseName = expenseName;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getReason() {
        return "Reason:\n" + reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getNotes() {
        return "Notes:\n" + notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Expense{" +
                "expenseDate=" + expenseDate +
                ", expenseName='" + expenseName + '\'' +
                ", category=" + category +
                ", cost=" + cost +
                ", reason='" + reason + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Expense expense = (Expense) o;
        return Objects.equals(expenseDate, expense.expenseDate) && Objects.equals(expenseName, expense.expenseName) && category == expense.category && Objects.equals(cost, expense.cost) && Objects.equals(reason, expense.reason) && Objects.equals(notes, expense.notes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expenseDate, expenseName, category, cost, reason, notes);
    }
}
