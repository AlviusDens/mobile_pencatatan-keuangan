package com.example.catatankos.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catatankos.databinding.ItemCategorySummaryBinding;
import com.example.catatankos.model.CategorySummary;
import com.example.catatankos.model.Expense;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for rendering monthly expense breakdowns per category on the Dashboard.
 */
public class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {

    private List<CategorySummary> items = new ArrayList<>();
    private long totalMonthExpense = 0L;

    public CategorySummaryAdapter() {
    }

    public void setData(List<CategorySummary> newItems, long totalMonthExpense) {
        if (newItems == null) {
            this.items = new ArrayList<>();
        } else {
            this.items = new ArrayList<>(newItems);
        }
        this.totalMonthExpense = Math.max(0L, totalMonthExpense);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategorySummaryBinding binding;

        ViewHolder(ItemCategorySummaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategorySummaryBinding binding = ItemCategorySummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategorySummary item = items.get(position);
        String category = item.getCategory();
        String displayCategory = (category == null || category.trim().isEmpty())
                ? "Lainnya"
                : category;

        ExpenseAdapter.bindCategoryBadge(
                holder.binding.flCategoryBadge,
                holder.binding.ivCategoryIcon,
                category);

        holder.binding.tvCategoryName.setText(displayCategory);
        holder.binding.tvTransactionCount.setText(item.getCount() + " transaksi");
        holder.binding.tvCategoryAmount.setText(Expense.formatRupiah(item.getTotalAmount()));

        int percentage = 0;
        if (totalMonthExpense > 0 && item.getTotalAmount() > 0) {
            percentage = (int) Math.round((item.getTotalAmount() * 100.0) / totalMonthExpense);
            percentage = Math.max(0, Math.min(100, percentage));
        }
        holder.binding.tvCategoryPercent.setText(percentage + "%");
        holder.binding.progressCategory.setProgress(percentage);
        holder.binding.progressCategory.setIndicatorColor(Expense.getCategoryColor(category));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
