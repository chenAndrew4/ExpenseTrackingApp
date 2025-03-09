package com.cs453.expensetrackingapp;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public class ExpenseDynamicFragment extends Fragment implements OnExpenseItemClickListener {

    private static final String ARG_EXPENSE_LIST = "arg_expense_list";
    private List<Expense> expenseList;
    public static ExpenseDynamicFragment newInstance(List<Expense> expenseList) {
        ExpenseDynamicFragment fragment = new ExpenseDynamicFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_EXPENSE_LIST, (Serializable) expenseList);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                expenseList = getArguments().getSerializable(ARG_EXPENSE_LIST, ArrayList.class);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the fragment layout that contains a RecyclerView
        View view = inflater.inflate(R.layout.fragment_expense_dynamic, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ExpenseRecyclerAdapter adapter = new ExpenseRecyclerAdapter(expenseList, this);
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onExpenseItemClick(Expense expense, int position, boolean delete) {
        // Show more info about the expense (e.g., open a detail dialog or fragment)
//        Toast.makeText(getContext(), "Clicked: " + expense.getExpenseName(), Toast.LENGTH_SHORT).show();
        RecyclerView recyclerView = getView().findViewById(R.id.recycler_view_expenses);
        if (delete) {
            if (recyclerView != null && recyclerView.getAdapter() instanceof ExpenseRecyclerAdapter) {
                ((ExpenseRecyclerAdapter) recyclerView.getAdapter()).removeItem(position);
            }
            // Remove the expense from the data source (map) maintained in MainActivity.
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                // Loop through each category list in the map and remove the expense.
                for (Map.Entry<Category, List<Expense>> entry : mainActivity.getExpenseMap().entrySet()) {
                    if (entry.getValue().remove(expense)) {
                        break;
                    }
                }
                // Refresh the totals after deletion.
                mainActivity.refreshTotals();
            }
        } else {
            // Handle edit action
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                // Loop through each category list in the map and remove the expense.
                for (Map.Entry<Category, List<Expense>> entry : mainActivity.getExpenseMap().entrySet()) {
                    if (entry.getValue().contains(expense)) {
                        mainActivity.showAddEditExpenseDialog(expense);
                        return;
                    }
                }
                mainActivity.showAddEditExpenseDialog(null);
            }
        }
    }

    @Override
    public void onExpenseItemLongClick(Expense expense, int position, View view) {
        // Show edit/delete options (e.g., using a PopupMenu)
        PopupMenu popup = new PopupMenu(getContext(), view);
        popup.setGravity(Gravity.CENTER);
        popup.getMenuInflater().inflate(R.menu.menu_expense_options, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.action_delete) {
                    // Remove the expense item
                    // You could call adapter.removeItem(position) here.
                    ((ExpenseRecyclerAdapter) Objects.requireNonNull(((RecyclerView) view.getParent()).getAdapter())).removeItem(position);
                    // Remove the expense from the data source (map) maintained in MainActivity.
                    if (getActivity() instanceof MainActivity) {
                        MainActivity mainActivity = (MainActivity) getActivity();
                        // Loop through each category list in the map and remove the expense.
                        for (Map.Entry<Category, List<Expense>> entry : mainActivity.getExpenseMap().entrySet()) {
                            if (entry.getValue().remove(expense)) {
                                break;
                            }
                        }
                        // Refresh the totals after deletion.
                        mainActivity.refreshTotals();
                    }
                        return true;
                } else if (item.getItemId() == R.id.action_edit) {
                    // Handle edit action
                    if (getActivity() instanceof MainActivity) {
                        MainActivity mainActivity = (MainActivity) getActivity();
                        // Loop through each category list in the map and remove the expense.
                        for (Map.Entry<Category, List<Expense>> entry : mainActivity.getExpenseMap().entrySet()) {
                            if (entry.getValue().contains(expense)) {
                                mainActivity.showAddEditExpenseDialog(expense);
                                return true;
                            }
                        }
                        mainActivity.showAddEditExpenseDialog(null);
                    }

                }
                return false;
            }
        });
        popup.show();
    }
}