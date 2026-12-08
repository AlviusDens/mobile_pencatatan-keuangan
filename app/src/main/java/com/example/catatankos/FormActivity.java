package com.example.catatankos;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.catatankos.databinding.ActivityFormBinding;
import com.example.catatankos.fragment.ExpenseFormFragment;

public class FormActivity extends AppCompatActivity {

    private ActivityFormBinding binding;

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

        if (savedInstanceState == null) {
            int expenseId = getIntent().getIntExtra(ExpenseFormFragment.ARG_EXPENSE_ID, -1);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, ExpenseFormFragment.newInstance(expenseId))
                    .commit();
        }
    }
}
