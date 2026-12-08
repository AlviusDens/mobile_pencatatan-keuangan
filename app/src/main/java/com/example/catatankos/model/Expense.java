package com.example.catatankos.model;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Expense {
    public static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList(
            "Makan & Minum",
            "Sewa Kos",
            "Transportasi",
            "Pulsa & Internet",
            "Laundry",
            "Kebutuhan Kuliah",
            "Lainnya"
    ));

    private final int id;
    private final String title;
    private final String category;
    private final long amount;
    private final String date; // format yyyy-MM-dd

    public Expense(int id, String title, String category, long amount, String date) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public long getAmount() { return amount; }
    public String getDate() { return date; }

    // Mengubah angka 1500000 menjadi "Rp 1.500.000"
    public static String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));
        return "Rp " + nf.format(amount);
    }

    /** Returns an ARGB accent color associated with the given expense category. */
    public static int getCategoryColor(String category) {
        if (category == null) {
            return 0xFF64748B;
        }
        switch (category) {
            case "Makan & Minum":
                return 0xFFEA580C;
            case "Sewa Kos":
                return 0xFF0F766E;
            case "Transportasi":
                return 0xFF0284C7;
            case "Pulsa & Internet":
                return 0xFF7C3AED;
            case "Laundry":
                return 0xFF0891B2;
            case "Kebutuhan Kuliah":
                return 0xFFD97706;
            default:
                return 0xFF64748B;
        }
    }

    /** Returns a soft ARGB background tint color associated with the given expense category. */
    public static int getCategoryTintColor(String category) {
        if (category == null) {
            return 0xFFF1F5F9;
        }
        switch (category) {
            case "Makan & Minum":
                return 0xFFFFEDD5;
            case "Sewa Kos":
                return 0xFFCCFBF1;
            case "Transportasi":
                return 0xFFE0F2FE;
            case "Pulsa & Internet":
                return 0xFFEDE9FE;
            case "Laundry":
                return 0xFFCFFAFE;
            case "Kebutuhan Kuliah":
                return 0xFFFEF3C7;
            default:
                return 0xFFF1F5F9;
        }
    }

    /** Returns a compact display label for the given expense category. */
    public static String getCategoryShortLabel(String category) {
        if (category == null || category.trim().isEmpty()) {
            return "Lainnya";
        }
        switch (category) {
            case "Makan & Minum":
                return "Makan";
            case "Transportasi":
                return "Transport";
            case "Pulsa & Internet":
                return "Internet";
            case "Kebutuhan Kuliah":
                return "Kuliah";
            default:
                return category;
        }
    }
}
