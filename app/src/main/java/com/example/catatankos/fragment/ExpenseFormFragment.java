package com.example.catatankos.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.catatankos.R;
import com.example.catatankos.databinding.FragmentExpenseFormBinding;
import com.example.catatankos.model.DatabaseHelper;
import com.example.catatankos.model.Expense;
import com.example.catatankos.util.RupiahTextWatcher;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Fragment for adding or editing an expense record.
 */
public class ExpenseFormFragment extends Fragment {

    public static final String ARG_EXPENSE_ID = "EXPENSE_ID";

    private static final String TAG_DATE_PICKER = "date_picker";
    private static final String STATE_DATE = "state_date";
    private static final String STATE_CATEGORY = "state_category";

    private FragmentExpenseFormBinding binding;
    private DatabaseHelper db;
    private int expenseId = -1; // -1 = add mode, otherwise edit mode
    private final Calendar calendar = Calendar.getInstance();
    private String selectedCategory = Expense.CATEGORIES.get(0);

    public ExpenseFormFragment() {
        // Required empty public constructor
    }

    /**
     * Creates a new instance of {@link ExpenseFormFragment}.
     *
     * @param expenseId Expense ID to edit, or {@code -1} to add a new expense.
     */
    public static ExpenseFormFragment newInstance(int expenseId) {
        ExpenseFormFragment fragment = new ExpenseFormFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_EXPENSE_ID, expenseId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExpenseFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());
        boolean restoring = savedInstanceState != null;

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                Expense.CATEGORIES);
        binding.actvCategory.setAdapter(categoryAdapter);
        binding.actvCategory.setOnItemClickListener((parent, itemView, position, id) ->
                selectedCategory = parent.getItemAtPosition(position).toString());

        // Pemisah ribuan otomatis saat mengetik nominal.
        binding.etAmount.addTextChangedListener(new RupiahTextWatcher());

        if (getArguments() != null) {
            expenseId = getArguments().getInt(ARG_EXPENSE_ID, -1);
        }

        if (expenseId != -1) {
            binding.tvFormTitle.setText(R.string.form_title_edit);
            binding.btnSave.setText(R.string.form_btn_update);

            Expense expense = db.getById(expenseId);
            if (expense == null) {
                // Data sudah dihapus; tidak ada yang bisa diubah.
                requireActivity().finish();
                return;
            }
            if (!restoring) {
                binding.etTitle.setText(expense.getTitle());
                binding.etAmount.setText(String.valueOf(expense.getAmount()));

                String category = expense.getCategory();
                selectedCategory = Expense.CATEGORIES.contains(category)
                        ? category
                        : Expense.CATEGORIES.get(0);

                String[] parts = expense.getDate().split("-");
                if (parts.length == 3) {
                    try {
                        calendar.set(
                                Integer.parseInt(parts[0]),
                                Integer.parseInt(parts[1]) - 1,
                                Integer.parseInt(parts[2]));
                    } catch (NumberFormatException ignored) {
                        // Tanggal tersimpan rusak: pakai hari ini.
                    }
                }
            }
        } else {
            binding.tvFormTitle.setText(R.string.form_title_add);
            binding.btnSave.setText(R.string.form_btn_save);
        }

        if (restoring) {
            calendar.setTimeInMillis(savedInstanceState.getLong(STATE_DATE, calendar.getTimeInMillis()));
            selectedCategory = savedInstanceState.getString(STATE_CATEGORY, selectedCategory);
        }

        binding.actvCategory.setText(selectedCategory, false);
        binding.etDate.setText(formatDate());

        binding.btnBack.setOnClickListener(v -> requireActivity().finish());
        binding.etDate.setOnClickListener(v -> showDatePicker());
        binding.tilDate.setEndIconOnClickListener(v -> showDatePicker());
        binding.btnSave.setOnClickListener(v -> save());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATE, calendar.getTimeInMillis());
        outState.putString(STATE_CATEGORY, selectedCategory);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private String formatDate() {
        return String.format(Locale.US, "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
    }

    private void showDatePicker() {
        if (getChildFragmentManager().findFragmentByTag(TAG_DATE_PICKER) != null) {
            return; // cegah dialog ganda saat diketuk dua kali
        }

        // MaterialDatePicker bekerja dalam UTC: konversi tanggal lokal -> tengah malam UTC.
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.form_pick_date)
                .setSelection(utc.getTimeInMillis())
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            Calendar picked = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            picked.setTimeInMillis(selection);
            calendar.set(
                    picked.get(Calendar.YEAR),
                    picked.get(Calendar.MONTH),
                    picked.get(Calendar.DAY_OF_MONTH));
            if (binding != null) {
                binding.etDate.setText(formatDate());
            }
        });
        picker.show(getChildFragmentManager(), TAG_DATE_PICKER);
    }

    private void save() {
        binding.tilTitle.setError(null);
        binding.tilAmount.setError(null);

        String title = binding.etTitle.getText() != null
                ? binding.etTitle.getText().toString().trim()
                : "";

        if (title.isEmpty()) {
            binding.tilTitle.setError(getString(R.string.form_error_title_empty));
            return;
        }

        long amount = RupiahTextWatcher.parse(binding.etAmount.getText());
        if (amount <= 0) {
            binding.tilAmount.setError(getString(R.string.form_error_amount_invalid));
            return;
        }

        Expense expense = new Expense(
                expenseId == -1 ? 0 : expenseId,
                title,
                selectedCategory,
                amount,
                formatDate());

        if (expenseId == -1) {
            db.insert(expense);
            Toast.makeText(requireContext(), R.string.msg_expense_added, Toast.LENGTH_SHORT).show();
        } else {
            db.update(expense);
            Toast.makeText(requireContext(), R.string.msg_expense_updated, Toast.LENGTH_SHORT).show();
        }
        requireActivity().finish();
    }
}
