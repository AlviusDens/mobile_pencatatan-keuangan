package com.example.catatankos;

import java.text.NumberFormat;
import java.util.Locale;

public class Expense {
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
}