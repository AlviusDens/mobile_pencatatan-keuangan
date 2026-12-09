package com.example.catatankos.util;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import com.example.catatankos.R;
import com.example.catatankos.model.Expense;

/** Ikon dan warna untuk tiap kategori (urutan sama dengan {@link Expense#CATEGORIES}). */
public final class CategoryStyle {

    private static final int[] ICONS = {
            R.drawable.ic_restaurant,
            R.drawable.ic_bus,
            R.drawable.ic_home,
            R.drawable.ic_receipt,
            R.drawable.ic_shopping_bag,
            R.drawable.ic_heart,
            R.drawable.ic_movie,
            R.drawable.ic_school,
            R.drawable.ic_more
    };

    private static final int[] COLORS = {
            Color.parseColor("#F97316"),
            Color.parseColor("#3B82F6"),
            Color.parseColor("#8B5CF6"),
            Color.parseColor("#EF4444"),
            Color.parseColor("#EC4899"),
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#06B6D4"),
            Color.parseColor("#6B7280")
    };

    private CategoryStyle() {
    }

    @ColorInt
    public static int color(@NonNull String category) {
        return COLORS[indexOf(category)];
    }

    /** Mengisi ImageView dengan ikon kategori berwarna di atas lingkaran transparan lembut. */
    public static void bindIcon(@NonNull ImageView view, @NonNull String category) {
        int index = indexOf(category);
        int color = COLORS[index];
        view.setImageResource(ICONS[index]);
        view.setImageTintList(ColorStateList.valueOf(color));

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ColorUtils.setAlphaComponent(color, 38));
        view.setBackground(circle);
    }

    private static int indexOf(String category) {
        int index = Expense.CATEGORIES.indexOf(category);
        return index >= 0 ? index : ICONS.length - 1;
    }
}
