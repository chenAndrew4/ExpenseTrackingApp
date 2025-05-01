package com.cs453.expensetrackingapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.Comparator;
import java.util.List;

// create a list of expense fragment
public class ExpensePageAdapter extends FragmentStateAdapter {
    private int currentYear;
    private int pageCount; // e.g., 12 pages for 12 months
    private ExpenseDataProvider dataProvider;

    private boolean groupByCategory;

    public ExpensePageAdapter(@NonNull FragmentActivity fragmentActivity, int pageCount, int currentYear, ExpenseDataProvider provider, boolean groupByCategory) {
        super(fragmentActivity);
        this.pageCount = pageCount;
        this.currentYear = currentYear;
        dataProvider = provider;
        this.groupByCategory = groupByCategory;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Assume position 0 is January, position 11 is December.
        int month = position + 1;
        List<Expense> filteredExpenses = dataProvider.getExpensesForMonth(currentYear, month);
        // sorting by date, increasing order
        filteredExpenses.sort((e1, e2) -> e1.getExpenseDate().compareTo(e2.getExpenseDate()));
        return ExpenseDynamicFragment.newInstance(filteredExpenses, groupByCategory);
    }

    @Override
    public int getItemCount() {
        return pageCount;
    }
}
