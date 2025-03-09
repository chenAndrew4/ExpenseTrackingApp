package com.cs453.expensetrackingapp;

import android.view.View;

public interface OnCategoryItemClickListener {
    void onCategoryExpenseItemClick(CategoryExpenseGroup categoryExpenseGroup, int position);
    void onCategoryExpenseItemLongClick(CategoryExpenseGroup categoryExpenseGroup, int position, View view);
}
