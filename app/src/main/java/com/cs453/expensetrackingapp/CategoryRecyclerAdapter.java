package com.cs453.expensetrackingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.math.RoundingMode;
import java.util.List;

public class CategoryRecyclerAdapter extends RecyclerView.Adapter<CategoryRecyclerAdapter.CategoryViewHolder> {
    private List<CategoryExpenseGroup> groupList;

    // Track which item is currently expanded. -1 means no item expanded.
    private int expandedPosition = -1;

    public CategoryRecyclerAdapter(List<CategoryExpenseGroup> groupList) {
        groupList.sort((e1, e2) -> e2.getTotalExpense().compareTo(e1.getTotalExpense()));
        this.groupList = groupList;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_expense, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryExpenseGroup group = groupList.get(position);
        // Determine if this position is the currently expanded one.
        final boolean isExpanded = position == expandedPosition;
        holder.bind(group, position, isExpanded);
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    public void removeItem(int position) {
        groupList.remove(position);
        notifyItemRemoved(position);
        // Reset expanded position if necessary.
        if (expandedPosition == position) {
            expandedPosition = -1;
        } else if (expandedPosition > position) {
            expandedPosition --; // Adjust for removed item.
        }
    }

    public class CategoryViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCategoryName, tvTotalExpense, tvAverageExpense;
        private RecyclerView recyclerExpenseDetails;
        private CardView cardView;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_category_expense);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvTotalExpense = itemView.findViewById(R.id.tv_total_expense);
            tvAverageExpense = itemView.findViewById(R.id.tv_average_expense);
            recyclerExpenseDetails = itemView.findViewById(R.id.recycler_expense_details);
            recyclerExpenseDetails.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
        }

        public void bind(CategoryExpenseGroup group, final int position, boolean isExpanded) {
            // Set the summary info.
            tvCategoryName.setText(group.getCategory().toString());
            tvTotalExpense.setText("T: $" + group.getTotalExpense().setScale(2, RoundingMode.HALF_UP).toString());
            tvAverageExpense.setText("Avg: $" + group.getAverageExpense());

            // Set up the inner RecyclerView using ExpenseDetailAdapter.
            CategoryExpenseDetailRecyclerAdapter detailAdapter = new CategoryExpenseDetailRecyclerAdapter(group.getExpenses());
            recyclerExpenseDetails.setAdapter(detailAdapter);

            // Initially, keep the details hidden.
            recyclerExpenseDetails.setVisibility(View.GONE);

            // Expand or collapse the expandable layout.
            recyclerExpenseDetails.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

            // When clicking on the card, toggle expansion.
            cardView.setOnClickListener(v -> {
                int currentPosition = getAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) return;
                int previousExpandedPosition = expandedPosition;
                if (isExpanded) {
                    // If already expanded, collapse.
                    expandedPosition = -1;
                } else {
                    // Expand this card and collapse previous one.
                    expandedPosition = currentPosition;
                }
                // Notify the adapter for both positions.
                if (previousExpandedPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(previousExpandedPosition);
                }
                notifyItemChanged(currentPosition);
            });
        }
    }
}
