package com.example.catatankos;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.catatankos.databinding.ActivityFormBinding;
import com.example.catatankos.fragment.ExpenseFormFragment;

/** Halaman tambah/ubah pengeluaran. Kirim {@link ExpenseFormFragment#ARG_EXPENSE_ID} untuk mode ubah. */
public class FormActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        ActivityFormBinding binding = ActivityFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Padding mengikuti status bar, navigation bar, dan keyboard agar tombol Simpan tetap terlihat.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        if (savedInstanceState == null) {
            int expenseId = getIntent().getIntExtra(ExpenseFormFragment.ARG_EXPENSE_ID, -1);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.form_container, ExpenseFormFragment.newInstance(expenseId))
                    .commit();
        }
    }
}
