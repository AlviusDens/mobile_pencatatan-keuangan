package com.example.catatankos.model;

import androidx.annotation.NonNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Data model for a single expense record. Dates are stored as {@code yyyy-MM-dd}.
 */
public class Expense {

    /** Urutan kategori dipakai juga oleh {@link com.example.catatankos.util.CategoryStyle}. */
    public static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList(
            "Makan & Minum",
            "Transportasi",
            "Kebutuhan Kos",
            "Tagihan",
            "Belanja",
            "Kesehatan",
            "Hiburan",
            "Pendidikan",
            "Lainnya"));

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private final int id;
    private final String title;
    private final String category;
    private final long amount;
    private final String date;

    public Expense(int id, @NonNull String title, @NonNull String category, long amount, @NonNull String date) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    public String getCategory() {
        return category;
    }

    public long getAmount() {
        return amount;
    }

    @NonNull
    public String getDate() {
        return date;
    }

    public boolean sameContent(@NonNull Expense other) {
        return id == other.id
                && amount == other.amount
                && title.equals(other.title)
                && category.equals(other.category)
                && date.equals(other.date);
    }

    /** Contoh: 1500000 -> "Rp 1.500.000" (deterministik, tidak tergantung locale perangkat). */
    @NonNull
    public static String formatRupiah(long amount) {
        StringBuilder digits = new StringBuilder(String.valueOf(Math.abs(amount)));
        for (int i = digits.length() - 3; i > 0; i -= 3) {
            digits.insert(i, '.');
        }
        return (amount < 0 ? "-Rp " : "Rp ") + digits;
    }

    /** Contoh: "2026-12-02" -> "2 Des 2026". Jika gagal diparse, nilai asli dikembalikan. */
    @NonNull
    public static String formatDisplayDate(@NonNull String isoDate) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            parser.setLenient(false);
            Date parsed = parser.parse(isoDate);
            if (parsed == null) {
                return isoDate;
            }
            return new SimpleDateFormat("d MMM yyyy", ID).format(parsed);
        } catch (ParseException e) {
            return isoDate;
        }
    }
}
