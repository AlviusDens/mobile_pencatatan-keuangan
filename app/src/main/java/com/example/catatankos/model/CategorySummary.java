package com.example.catatankos.model;

/**
 * Immutable aggregated summary of expenses for a single category.
 */
public class CategorySummary {
    private final String category;
    private final long totalAmount;
    private final int count;

    public CategorySummary(String category, long totalAmount, int count) {
        this.category = category;
        this.totalAmount = totalAmount;
        this.count = count;
    }

    public String getCategory() {
        return category;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public int getCount() {
        return count;
    }
}
