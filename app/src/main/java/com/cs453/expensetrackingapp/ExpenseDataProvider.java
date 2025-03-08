package com.cs453.expensetrackingapp;

import android.view.MenuItem;

import androidx.annotation.NonNull;

import java.util.List;

public interface ExpenseDataProvider {
    // Handle toolbar back navigation.
//    boolean onOptionsItemSelected(@NonNull MenuItem item);

    List<Expense> getExpensesForMonth(int year, int month);

    List<Expense> getExpensesForDay(int year, int month, int day);
}
