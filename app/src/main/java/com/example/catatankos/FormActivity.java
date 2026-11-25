package com.example.catatankos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.catatankos.databinding.ActivityFormBinding;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FormActivity extends AppCompatActivity {

    private ActivityFormBinding binding;
    private DatabaseHelper db;
    private int expenseId = -1; // -1 = mode tambah, selain itu = mode edit
    private final Calendar calendar = Calendar.getInstance();

    private final List<String> categories = Arrays.asList(
            "Makan & Minum", "Sewa Kos", "Transportasi",
            "Pulsa & Internet", "Laundry", "Kebutuhan Kuliah", "Lainnya");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        binding.spCategory.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categories));

        // Cek apakah halaman ini dibuka untuk edit
        expenseId = getIntent().getIntExtra("EXPENSE_ID", -1);
        if (expenseId != -1) {
            binding.tvFormTitle.setText("Edit Pengeluaran");
            Expense expense = db.getById(expenseId);
            if (expense != null) {
                binding.etTitle.setText(expense.getTitle());
                binding.etAmount.setText(String.valueOf(expense.getAmount()));
                binding.spCategory.setSelection(
                        Math.max(categories.indexOf(expense.getCategory()), 0));

                String[] p = expense.getDate().split("-");
                calendar.set(Integer.parseInt(p[0]),
                        Integer.parseInt(p[1]) - 1,
                        Integer.parseInt(p[2]));
            }
        }
        binding.etDate.setText(formatDate());

        binding.etDate.setOnClickListener(v -> showDatePicker());
        binding.btnSave.setOnClickListener(v -> save());
    }

    private String formatDate() {
        return String.format(Locale.US, "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            calendar.set(year, month, day);
            binding.etDate.setText(formatDate());
        },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String title = binding.etTitle.getText().toString().trim();
        String amountText = binding.etAmount.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etTitle.setError("Nama pengeluaran wajib diisi");
            return;
        }

        long amount;
        try {
            amount = Long.parseLong(amountText);
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            binding.etAmount.setError("Isi jumlah dengan angka lebih dari 0");
            return;
        }

        Expense expense = new Expense(
                expenseId == -1 ? 0 : expenseId,
                title,
                binding.spCategory.getSelectedItem().toString(),
                amount,
                formatDate());

        if (expenseId == -1) {
            db.insert(expense); // CREATE
            Toast.makeText(this, "Pengeluaran ditambahkan", Toast.LENGTH_SHORT).show();
        } else {
            db.update(expense); // UPDATE
            Toast.makeText(this, "Pengeluaran diperbarui", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}