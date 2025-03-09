package com.cs453.expensetrackingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class CategoryExpenseDetailRecyclerAdapter extends RecyclerView.Adapter<CategoryExpenseDetailRecyclerAdapter.DetailViewHolder> {
    private List<Expense> expenseList;

    public CategoryExpenseDetailRecyclerAdapter(List<Expense> expenseList) {
        // Sort the list in decreasing order (for example, by cost)
        this.expenseList = expenseList;
        this.expenseList.sort((e1, e2) -> e2.getCost().compareTo(e1.getCost()));
    }

    @NonNull
    @Override
    public DetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_expense_detail, parent, false);
        return new DetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DetailViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public static class DetailViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvDate, tvCost;

        public DetailViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_detail_expense_name);
            tvDate = itemView.findViewById(R.id.tv_detail_expense_date);
            tvCost = itemView.findViewById(R.id.tv_detail_expense_cost);
        }

        public void bind(Expense expense) {
            tvName.setText(expense.getExpenseName());
            tvDate.setText(expense.getExpenseDate().toString());
            // Format the cost to 2 decimal places.
            tvCost.setText("$" + expense.getCost().setScale(2, RoundingMode.HALF_UP).toString());
        }
    }
}
