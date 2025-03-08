package com.cs453.expensetrackingapp;

import android.icu.math.BigDecimal;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.math.RoundingMode;
import java.util.List;

public class ExpenseRecyclerAdapter extends RecyclerView.Adapter<ExpenseRecyclerAdapter.ExpenseViewHolder> {
    private List<Expense> expenseList;

    private OnExpenseItemClickListener listener;

    // Track which item is currently expanded. -1 means no item expanded.
    private int expandedPosition = -1;

    public ExpenseRecyclerAdapter(List<Expense> expenseList, OnExpenseItemClickListener listener) {
        this.expenseList = expenseList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        // Determine if this position is the currently expanded one.
        final boolean isExpanded = position == expandedPosition;
        holder.bind(expense, position, listener, isExpanded);
    }

    @Override
    public int getItemCount() {
        return expenseList != null ? expenseList.size() : 0;
    }

    public void removeItem(int position) {
        expenseList.remove(position);
        notifyItemRemoved(position);
        // Reset expanded position if necessary.
        if (expandedPosition == position) {
            expandedPosition = -1;
        } else if (expandedPosition > position) {
            expandedPosition --; // Adjust for removed item.
        }
    }

    public class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private TextView expenseName;
        private TextView expenseDate;
        private TextView expenseCost;
        private TextView expenseCategory;
        private TextView expenseReason;
        private TextView expenseNotes;

        private Button buttonEdit, buttonDelete;
        private LinearLayout expandableLayout;
        private CardView cardView;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            expenseName = itemView.findViewById(R.id.expense_name);
            expenseDate = itemView.findViewById(R.id.expense_date);
            expenseCost = itemView.findViewById(R.id.expense_cost);
            expenseCategory = itemView.findViewById(R.id.expense_category);
            expenseReason = itemView.findViewById(R.id.expense_reason);
            expenseNotes = itemView.findViewById(R.id.expense_notes);
            expandableLayout = itemView.findViewById(R.id.expandable_layout);
            buttonEdit = itemView.findViewById(R.id.button_edit);
            buttonDelete = itemView.findViewById(R.id.button_delete);
            cardView = itemView.findViewById(R.id.item_expense_card_view);
        }

        /**
         * Bind the Expense object's data to the UI elements.
         */
        public void bind(Expense expense, final int position, final OnExpenseItemClickListener listener, boolean isExpanded) {
            expenseName.setText(expense.getExpenseName());
            expenseDate.setText(expense.getExpenseDate().toString());
            expenseCost.setText(String.valueOf(expense.getCost().setScale(2, RoundingMode.HALF_UP)));
            expenseCategory.setText(expense.getCategory().toString());
            expenseReason.setText(expense.getReason());
            expenseNotes.setText(expense.getNotes());
            // Set initial state: collapsed
            expandableLayout.setVisibility(View.GONE);

            // Expand or collapse the expandable layout.
            expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

            // Toggle expansion on click of the card view
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int currentPosition = getAdapterPosition();
                    if (currentPosition != RecyclerView.NO_POSITION) {

                        int previousExpandedPosition = expandedPosition;
                        if (isExpanded) {
                            // Collapse this item if it's already expanded.
                            expandedPosition = -1;
                        } else {
                            // Expand this item.
                            expandedPosition = currentPosition;
                        }
                        // Notify both the previously expanded item and the current item to refresh
                        if (previousExpandedPosition != RecyclerView.NO_POSITION)
                            notifyItemChanged(previousExpandedPosition);
                        notifyItemChanged(currentPosition);
                    }
                }
            });

            // Set onClick listeners for edit and delete buttons
            buttonEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Handle edit action
                    listener.onExpenseItemClick(expense, position); // Or a specific edit callback
                }
            });
            buttonDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Handle delete action
                    listener.onExpenseItemClick(expense, position);
                }
            });

            // Set long-click listener for edit/delete options
            cardView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    listener.onExpenseItemLongClick(expense, position, v);
                    return true;
                }
            });
        }
    }
}
