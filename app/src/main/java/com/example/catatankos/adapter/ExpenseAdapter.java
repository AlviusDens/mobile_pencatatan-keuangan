package com.example.catatankos.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catatankos.databinding.ItemExpenseBinding;
import com.example.catatankos.model.Expense;
import com.example.catatankos.util.CategoryStyle;

import java.util.ArrayList;
import java.util.List;

/** Adapter daftar pengeluaran. Tombol hapus bisa disembunyikan (mis. di Dashboard). */
public class ExpenseAdapter extends ListAdapter<Expense, ExpenseAdapter.ViewHolder> {

    /** Callback aksi pada item pengeluaran. */
    public interface OnExpenseActionListener {
        void onItemClick(Expense expense);

        void onDeleteClick(Expense expense);
    }

    private static final DiffUtil.ItemCallback<Expense> DIFF = new DiffUtil.ItemCallback<Expense>() {
        @Override
        public boolean areItemsTheSame(@NonNull Expense oldItem, @NonNull Expense newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Expense oldItem, @NonNull Expense newItem) {
            return oldItem.sameContent(newItem);
        }
    };

    private final OnExpenseActionListener listener;
    private final boolean showDelete;

    public ExpenseAdapter(@NonNull OnExpenseActionListener listener) {
        this(listener, true);
    }

    public ExpenseAdapter(@NonNull OnExpenseActionListener listener, boolean showDelete) {
        super(DIFF);
        this.listener = listener;
        this.showDelete = showDelete;
    }

    public void setData(@NonNull List<Expense> data) {
        submitList(new ArrayList<>(data));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExpenseBinding binding = ItemExpenseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = getItem(position);
        ItemExpenseBinding b = holder.binding;

        b.tvTitle.setText(expense.getTitle());
        b.tvMeta.setText(expense.getCategory() + " \u2022 " + Expense.formatDisplayDate(expense.getDate()));
        b.tvAmount.setText(Expense.formatRupiah(expense.getAmount()));
        CategoryStyle.bindIcon(b.ivCategoryIcon, expense.getCategory());

        b.getRoot().setOnClickListener(v -> listener.onItemClick(expense));
        b.btnDelete.setVisibility(showDelete ? View.VISIBLE : View.GONE);
        b.btnDelete.setOnClickListener(v -> listener.onDeleteClick(expense));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemExpenseBinding binding;

        ViewHolder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
