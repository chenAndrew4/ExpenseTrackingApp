package com.cs453.expensetrackingapp;

import android.view.MenuItem;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Map;

public interface ExpenseDataProvider {
    List<Expense> getExpensesForMonth(int year, int month);

    List<Expense> getExpensesForDay(int year, int month, int day);

    Map<Category, List<Expense>> getExpenseMap();
}
