package com.example.courseworkhybridadminapp.ui.manager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.model.Expense;

import java.util.List;

public class ExpenseManager extends RecyclerView.Adapter<ExpenseManager.ExpenseViewHolder> {

    public interface OnExpenseActionListener {
        void onEditClick(Expense expense);
        void onDeleteClick(Expense expense);
    }

    private final Context context;
    private List<Expense> expenseList;
    private final OnExpenseActionListener listener;

    public ExpenseManager(Context context, List<Expense> expenseList,
                          OnExpenseActionListener listener) {
        this.context     = context;
        this.expenseList = expenseList;
        this.listener    = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.tvTitle.setText(expense.getTitle());
        holder.tvAmount.setText(String.format("$%,.0f", expense.getAmount()));
        holder.tvCategory.setText("🏷 " + expense.getCategory());
        holder.tvDate.setText("📅 " + expense.getDate());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(expense);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(expense);
        });
    }

    @Override
    public int getItemCount() { return expenseList != null ? expenseList.size() : 0; }

    public void updateData(List<Expense> newList) {
        this.expenseList = newList;
        notifyDataSetChanged();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvCategory, tvDate;
        Button   btnEdit, btnDelete;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle    = itemView.findViewById(R.id.tvExpenseTitle);
            tvAmount   = itemView.findViewById(R.id.tvAmount);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate     = itemView.findViewById(R.id.tvDate);
            btnEdit    = itemView.findViewById(R.id.btnEditExpense);
            btnDelete  = itemView.findViewById(R.id.btnDeleteExpense);
        }
    }
}