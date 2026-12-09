package com.example.catatankos.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite storage untuk data pengeluaran.
 * Tanggal disimpan sebagai teks {@code yyyy-MM-dd} sehingga bisa difilter dengan LIKE per bulan.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "catatan_kos_v2.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "expenses";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_CATEGORY = "category";
    private static final String COL_AMOUNT = "amount";
    private static final String COL_DATE = "date";

    private static final String ORDER_NEWEST = COL_DATE + " DESC, " + COL_ID + " DESC";

    public DatabaseHelper(@NonNull Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_AMOUNT + " INTEGER NOT NULL, "
                + COL_DATE + " TEXT NOT NULL)");
        db.execSQL("CREATE INDEX idx_expenses_date ON " + TABLE + "(" + COL_DATE + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Tambahkan migrasi di sini saat DB_VERSION dinaikkan. Jangan DROP TABLE di produksi.
    }

    // ---------------------------------------------------------------- CRUD

    public long insert(@NonNull Expense expense) {
        return getWritableDatabase().insert(TABLE, null, toValues(expense));
    }

    public int update(@NonNull Expense expense) {
        return getWritableDatabase().update(TABLE, toValues(expense),
                COL_ID + " = ?", new String[]{String.valueOf(expense.getId())});
    }

    public int delete(int id) {
        return getWritableDatabase().delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    @Nullable
    public Expense getById(int id) {
        try (Cursor c = getReadableDatabase().query(TABLE, null,
                COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    @NonNull
    public List<Expense> getAll() {
        return queryExpenses(null);
    }

    @NonNull
    public List<Expense> getRecentExpenses(int limit) {
        return queryExpenses(String.valueOf(limit));
    }

    // ---------------------------------------------------------------- Agregat

    /** @param yearMonth format {@code yyyy-MM} */
    public long getTotalByMonth(@NonNull String yearMonth) {
        return queryLong("SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM " + TABLE
                + " WHERE " + COL_DATE + " LIKE ?", yearMonth + "%");
    }

    /** @param yearMonth format {@code yyyy-MM} */
    public int getCountByMonth(@NonNull String yearMonth) {
        return (int) queryLong("SELECT COUNT(*) FROM " + TABLE
                + " WHERE " + COL_DATE + " LIKE ?", yearMonth + "%");
    }

    /** @param date format {@code yyyy-MM-dd} */
    public long getTodayTotal(@NonNull String date) {
        return queryLong("SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM " + TABLE
                + " WHERE " + COL_DATE + " = ?", date);
    }

    @NonNull
    public List<CategorySummary> getCategorySummariesByMonth(@NonNull String yearMonth) {
        List<CategorySummary> result = new ArrayList<>();
        String sql = "SELECT " + COL_CATEGORY + ", SUM(" + COL_AMOUNT + ") AS total, COUNT(*) AS cnt"
                + " FROM " + TABLE
                + " WHERE " + COL_DATE + " LIKE ?"
                + " GROUP BY " + COL_CATEGORY
                + " ORDER BY total DESC";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{yearMonth + "%"})) {
            while (c.moveToNext()) {
                result.add(new CategorySummary(c.getString(0), c.getLong(1), c.getInt(2)));
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- Helper

    private long queryLong(String sql, String arg) {
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{arg})) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    private List<Expense> queryExpenses(@Nullable String limit) {
        List<Expense> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, null, null, null, null, ORDER_NEWEST, limit)) {
            while (c.moveToNext()) {
                result.add(fromCursor(c));
            }
        }
        return result;
    }

    private static ContentValues toValues(Expense e) {
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, e.getTitle());
        v.put(COL_CATEGORY, e.getCategory());
        v.put(COL_AMOUNT, e.getAmount());
        v.put(COL_DATE, e.getDate());
        return v;
    }

    private static Expense fromCursor(Cursor c) {
        return new Expense(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getLong(c.getColumnIndexOrThrow(COL_AMOUNT)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)));
    }
}
