package com.kajio.moneytrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.models.Expense;
import com.kajio.moneytrack.utils.CurrencyUtils;
import com.kajio.moneytrack.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {
    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
    }

    private final List<Expense> expenses = new ArrayList<>();
    private final OnExpenseClickListener listener;

    public ExpenseAdapter(OnExpenseClickListener listener) {
        this.listener = listener;
    }

    public void setExpenses(List<Expense> items) {
        List<Expense> newItems = items == null ? new ArrayList<>() : new ArrayList<>(items);
        DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return expenses.size();
            }

            @Override
            public int getNewListSize() {
                return newItems.size();
            }

            @Override
            public boolean areItemsTheSame(int oldPosition, int newPosition) {
                String oldId = expenses.get(oldPosition).getId();
                String newId = newItems.get(newPosition).getId();
                return oldId != null && oldId.equals(newId);
            }

            @Override
            public boolean areContentsTheSame(int oldPosition, int newPosition) {
                return sameContent(expenses.get(oldPosition), newItems.get(newPosition));
            }
        });
        expenses.clear();
        expenses.addAll(newItems);
        result.dispatchUpdatesTo(this);
    }

    private boolean sameContent(Expense first, Expense second) {
        return Double.compare(first.getMontant(), second.getMontant()) == 0
                && first.getDate() == second.getDate()
                && Objects.equals(first.getCategorie(), second.getCategorie())
                && Objects.equals(first.getDescription(), second.getDescription())
                && Objects.equals(first.getImageUrl(), second.getImageUrl())
                && Objects.equals(first.getUserId(), second.getUserId());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.amount.setText(CurrencyUtils.format(expense.getMontant()));
        holder.category.setText(expense.getCategorie());
        holder.date.setText(DateUtils.formatDate(expense.getDate()));
        holder.description.setText(expense.getDescription());

        String imageUrl = expense.getImageUrl();
        if (imageUrl == null || imageUrl.isEmpty()) {
            holder.receipt.setVisibility(View.GONE);
        } else {
            holder.receipt.setVisibility(View.VISIBLE);
            Glide.with(holder.receipt).load(imageUrl).into(holder.receipt);
        }

        holder.itemView.setOnClickListener(view -> listener.onExpenseClick(expense));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView receipt;
        final TextView amount;
        final TextView category;
        final TextView date;
        final TextView description;

        ViewHolder(View itemView) {
            super(itemView);
            receipt = itemView.findViewById(R.id.imageExpenseReceipt);
            amount = itemView.findViewById(R.id.textExpenseAmount);
            category = itemView.findViewById(R.id.textExpenseCategory);
            date = itemView.findViewById(R.id.textExpenseDate);
            description = itemView.findViewById(R.id.textExpenseDescription);
        }
    }
}
