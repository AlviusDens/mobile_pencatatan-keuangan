package com.example.catatankos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "catatan_kos.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "expenses";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_CATEGORY = "category";
    private static final String COL_AMOUNT = "amount";
    private static final String COL_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_AMOUNT + " INTEGER NOT NULL, "
                + COL_DATE + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // Mengubah satu baris Cursor menjadi objek Expense
    private Expense cursorToExpense(Cursor c) {
        return new Expense(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getLong(c.getColumnIndexOrThrow(COL_AMOUNT)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE))
        );
    }

    // Mengubah objek Expense menjadi ContentValues untuk insert/update
    private ContentValues toValues(Expense e) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, e.getTitle());
        values.put(COL_CATEGORY, e.getCategory());
        values.put(COL_AMOUNT, e.getAmount());
        values.put(COL_DATE, e.getDate());
        return values;
    }

    // ===== CREATE =====
    public long insert(Expense expense) {
        return getWritableDatabase().insert(TABLE, null, toValues(expense));
    }

    // ===== READ =====
    public List<Expense> getAll() {
        List<Expense> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, null, null, null, null, null,
                COL_DATE + " DESC, " + COL_ID + " DESC")) {
            while (cursor.moveToNext()) {
                list.add(cursorToExpense(cursor));
            }
        }
        return list;
    }

    public Expense getById(int id) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursorToExpense(cursor);
            }
        }
        return null;
    }

    // Total pengeluaran dalam satu bulan, yearMonth contoh: "2026-11"
    public long getTotalByMonth(String yearMonth) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE
                        + " WHERE " + COL_DATE + " LIKE ?",
                new String[]{yearMonth + "%"})) {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }
        return 0L;
    }

    // ===== UPDATE =====
    public int update(Expense expense) {
        return getWritableDatabase().update(
                TABLE, toValues(expense), COL_ID + " = ?",
                new String[]{String.valueOf(expense.getId())});
    }

    // ===== DELETE =====
    public int delete(int id) {
        return getWritableDatabase().delete(
                TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}