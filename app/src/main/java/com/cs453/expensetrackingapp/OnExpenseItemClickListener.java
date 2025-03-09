package com.cs453.expensetrackingapp;

import android.view.View;

public interface OnExpenseItemClickListener {
    void onExpenseItemClick(Expense expense, int position, boolean delete);
    void onExpenseItemLongClick(Expense expense, int position, View view);
}
