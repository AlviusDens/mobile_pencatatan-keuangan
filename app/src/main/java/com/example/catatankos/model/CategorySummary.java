package com.example.catatankos.model;

import androidx.annotation.NonNull;

/** Total pengeluaran per kategori dalam satu periode. */
public class CategorySummary {

    private final String category;
    private final long total;
    private final int count;

    public CategorySummary(@NonNull String category, long total, int count) {
        this.category = category;
        this.total = total;
        this.count = count;
    }

    @NonNull
    public String getCategory() {
        return category;
    }

    public long getTotal() {
        return total;
    }

    public int getCount() {
        return count;
    }
}
