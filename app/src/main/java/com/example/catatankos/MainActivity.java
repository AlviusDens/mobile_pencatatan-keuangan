package com.example.catatankos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.catatankos.databinding.ActivityMainBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseHelper db;
    private ExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        adapter = new ExpenseAdapter(new ExpenseAdapter.OnExpenseActionListener() {
            @Override
            public void onItemClick(Expense expense) {
                // UPDATE: buka form dalam mode edit
                Intent intent = new Intent(MainActivity.this, FormActivity.class);
                intent.putExtra("EXPENSE_ID", expense.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Expense expense) {
                confirmDelete(expense);
            }
        });

        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExpenses.setAdapter(adapter);

        // CREATE: buka form dalam mode tambah
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FormActivity.class)));
    }

    // Data dimuat ulang setiap kembali dari FormActivity
    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    // READ
    private void loadData() {
        List<Expense> list = db.getAll();
        adapter.setData(list);
        binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);

        Date now = new Date();
        String yearMonth = new SimpleDateFormat("yyyy-MM", Locale.US).format(now);
        String namaBulan = new SimpleDateFormat("MMMM yyyy",
                Locale.forLanguageTag("id-ID")).format(now);

        binding.tvBulan.setText("Total pengeluaran " + namaBulan);
        binding.tvTotal.setText(Expense.formatRupiah(db.getTotalByMonth(yearMonth)));
    }

    // DELETE
    private void confirmDelete(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus pengeluaran?")
                .setMessage("\"" + expense.getTitle() + "\" akan dihapus permanen.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    db.delete(expense.getId());
                    loadData();
                    Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}