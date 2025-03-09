package com.cs453.expensetrackingapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.Comparator;
import java.util.List;

public class ExpenseDayPageAdapter extends FragmentStateAdapter {
    private int daysInMonth;
    private int year;
    private int month; // 1-12
    private ExpenseDataProvider dataProvider;

    private boolean groupByCategory;

    public ExpenseDayPageAdapter(@NonNull FragmentActivity fragmentActivity, int daysInMonth, int year, int month, ExpenseDataProvider provider, boolean groupByCategory) {
        super(fragmentActivity);
        this.daysInMonth = daysInMonth;
        this.year = year;
        this.month = month;
        this.dataProvider = provider;
        this.groupByCategory = groupByCategory;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // position 0 represents day 1
        int day = position + 1;
        List<Expense> filteredExpenses = dataProvider.getExpensesForDay(year, month, day);
        filteredExpenses.sort(new Comparator<Expense>() {
            @Override
            public int compare(Expense e1, Expense e2) {
                return e1.getExpenseDate().compareTo(e2.getExpenseDate());
            }
        });
        // Reuse ExpenseDynamicFragment (which shows a list) to display expenses for that day.
        return ExpenseDynamicFragment.newInstance(filteredExpenses, groupByCategory);
    }

    @Override
    public int getItemCount() {
        return daysInMonth;
    }
}
