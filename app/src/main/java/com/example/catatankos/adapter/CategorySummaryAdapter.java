package com.example.catatankos.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catatankos.R;
import com.example.catatankos.databinding.ItemCategorySummaryBinding;
import com.example.catatankos.model.CategorySummary;
import com.example.catatankos.model.Expense;
import com.example.catatankos.util.CategoryStyle;

import java.util.ArrayList;
import java.util.List;

/** Menampilkan ringkasan pengeluaran per kategori beserta persentasenya. */
public class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {

    private final List<CategorySummary> items = new ArrayList<>();
    private long grandTotal;

    public void setData(@NonNull List<CategorySummary> data, long total) {
        items.clear();
        items.addAll(data);
        grandTotal = total;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemCategorySummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategorySummary summary = items.get(position);
        ItemCategorySummaryBinding b = holder.binding;

        int percent = grandTotal > 0
                ? (int) Math.round(summary.getTotal() * 100.0 / grandTotal)
                : 0;

        b.tvCategory.setText(summary.getCategory());
        b.tvAmount.setText(Expense.formatRupiah(summary.getTotal()));
        b.tvPercent.setText(b.getRoot().getContext().getString(R.string.percent_format, percent));
        b.progressCategory.setProgress(Math.min(100, percent));
        b.progressCategory.setIndicatorColor(CategoryStyle.color(summary.getCategory()));
        CategoryStyle.bindIcon(b.ivCategoryIcon, summary.getCategory());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategorySummaryBinding binding;

        ViewHolder(ItemCategorySummaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
