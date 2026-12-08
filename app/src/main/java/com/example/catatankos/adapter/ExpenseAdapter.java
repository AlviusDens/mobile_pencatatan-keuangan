package com.example.catatankos.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catatankos.R;
import com.example.catatankos.databinding.ItemExpenseBinding;
import com.example.catatankos.model.Expense;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for rendering expense entries with category styling and optional delete action.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    public interface OnExpenseActionListener {
        void onItemClick(Expense expense);
        void onDeleteClick(Expense expense);
    }

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private List<Expense> items = new ArrayList<>();
    private final OnExpenseActionListener listener;
    private final boolean showDeleteButton;

    public ExpenseAdapter(OnExpenseActionListener listener) {
        this(listener, true);
    }

    public ExpenseAdapter(OnExpenseActionListener listener, boolean showDeleteButton) {
        this.listener = listener;
        this.showDeleteButton = showDeleteButton;
    }

    public void setData(List<Expense> newItems) {
        if (newItems == null) {
            this.items = new ArrayList<>();
        } else {
            this.items = new ArrayList<>(newItems);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemExpenseBinding binding;

        ViewHolder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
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
        Expense item = items.get(position);
        String category = item.getCategory();

        bindCategoryBadge(holder.binding.flCategoryBadge, holder.binding.ivCategoryIcon, category);

        holder.binding.tvTitle.setText(item.getTitle());
        holder.binding.tvInfo.setText(
                Expense.getCategoryShortLabel(category) + " • " + formatDate(item.getDate()));
        holder.binding.tvAmount.setText(Expense.formatRupiah(item.getAmount()));

        holder.binding.btnDelete.setVisibility(showDeleteButton ? View.VISIBLE : View.GONE);

        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
        holder.binding.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Applies the category's tint background, icon drawable, and accent tint to a badge container.
     */
    static void bindCategoryBadge(
            @NonNull View badgeContainer,
            @NonNull ImageView iconView,
            String category) {
        int color = Expense.getCategoryColor(category);
        int tintColor = Expense.getCategoryTintColor(category);
        badgeContainer.setBackgroundTintList(ColorStateList.valueOf(tintColor));
        iconView.setImageResource(getCategoryIconRes(category));
        ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(color));
    }

    /**
     * Maps an expense category string to its corresponding vector drawable resource.
     */
    @DrawableRes
    static int getCategoryIconRes(String category) {
        if (category == null) {
            return R.drawable.ic_cat_other;
        }
        switch (category) {
            case "Makan & Minum":
                return R.drawable.ic_cat_food;
            case "Sewa Kos":
                return R.drawable.ic_cat_rent;
            case "Transportasi":
                return R.drawable.ic_cat_transport;
            case "Pulsa & Internet":
                return R.drawable.ic_cat_internet;
            case "Laundry":
                return R.drawable.ic_cat_laundry;
            case "Kebutuhan Kuliah":
                return R.drawable.ic_cat_study;
            default:
                return R.drawable.ic_cat_other;
        }
    }

    private static String formatDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            parser.setLenient(false);
            Date parsed = parser.parse(rawDate.trim());
            if (parsed != null) {
                SimpleDateFormat formatter = new SimpleDateFormat("d MMM yyyy", ID_LOCALE);
                return formatter.format(parsed);
            }
        } catch (ParseException ignored) {
            // Fall back to the raw date string when unexpected formats appear.
        }
        return rawDate;
    }
}
