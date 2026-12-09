package com.example.catatankos.fragment;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.catatankos.FormActivity;
import com.example.catatankos.R;
import com.example.catatankos.adapter.ExpenseAdapter;
import com.example.catatankos.databinding.FragmentExpenseListBinding;
import com.example.catatankos.model.DatabaseHelper;
import com.example.catatankos.model.Expense;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Fragment displaying the monthly expense summary, search/category filters, and expense list.
 */
public class ExpenseListFragment extends Fragment {

    private FragmentExpenseListBinding binding;
    private DatabaseHelper db;
    private ExpenseAdapter adapter;

    private List<Expense> allExpenses = new ArrayList<>();
    @Nullable
    private String selectedCategory = null;
    private String searchQuery = "";

    public ExpenseListFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExpenseListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());

        adapter = new ExpenseAdapter(new ExpenseAdapter.OnExpenseActionListener() {
            @Override
            public void onItemClick(Expense expense) {
                Intent intent = new Intent(requireContext(), FormActivity.class);
                intent.putExtra(ExpenseFormFragment.ARG_EXPENSE_ID, expense.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Expense expense) {
                confirmDelete(expense);
            }
        });

        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvExpenses.setAdapter(adapter);

        setupCategoryChips();
        setupSearch();

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FormActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupCategoryChips() {
        binding.chipGroupCategories.removeAllViews();

        Chip allChip = createFilterChip(getString(R.string.notes_filter_all), null);
        binding.chipGroupCategories.addView(allChip);
        if (selectedCategory == null) {
            allChip.setChecked(true);
        }

        for (String category : Expense.CATEGORIES) {
            Chip chip = createFilterChip(category, category);
            binding.chipGroupCategories.addView(chip);
            if (category.equals(selectedCategory)) {
                chip.setChecked(true);
            }
        }

        // Membutuhkan Material Components 1.5.0+ (setOnCheckedStateChangeListener).
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = null;
            } else {
                View checkedView = group.findViewById(checkedIds.get(0));
                Object tag = checkedView != null ? checkedView.getTag() : null;
                selectedCategory = tag != null ? tag.toString() : null;
            }
            applyFilters();
        });
    }

    private Chip createFilterChip(String label, @Nullable String categoryTag) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(categoryTag);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setEnsureMinTouchTargetSize(false);

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };

        int checkedBg = ContextCompat.getColor(requireContext(), R.color.primary_container);
        int uncheckedBg = ContextCompat.getColor(requireContext(), R.color.surface_card);
        chip.setChipBackgroundColor(new ColorStateList(states, new int[]{checkedBg, uncheckedBg}));

        int checkedText = ContextCompat.getColor(requireContext(), R.color.on_primary_container);
        int uncheckedText = ContextCompat.getColor(requireContext(), R.color.text_secondary);
        chip.setTextColor(new ColorStateList(states, new int[]{checkedText, uncheckedText}));

        int checkedStroke = ContextCompat.getColor(requireContext(), R.color.primary_adaptive);
        int uncheckedStroke = ContextCompat.getColor(requireContext(), R.color.outline);
        chip.setChipStrokeColor(new ColorStateList(states, new int[]{checkedStroke, uncheckedStroke}));
        chip.setChipStrokeWidth(getResources().getDisplayMetrics().density);

        return chip;
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed
            }
        });
    }

    private void loadData() {
        if (binding == null) {
            return;
        }
        allExpenses = db.getAll();

        Date now = new Date();
        String yearMonth = new SimpleDateFormat("yyyy-MM", Locale.US).format(now);
        String monthName = new SimpleDateFormat("MMMM yyyy",
                Locale.forLanguageTag("id-ID")).format(now);

        long monthTotal = db.getTotalByMonth(yearMonth);
        int monthCount = db.getCountByMonth(yearMonth);

        binding.tvSubtitle.setText(getString(R.string.notes_subtitle_format, monthName, monthCount));
        binding.tvTotal.setText(Expense.formatRupiah(monthTotal));

        applyFilters();
    }

    private void applyFilters() {
        if (binding == null) {
            return;
        }

        String queryLower = searchQuery.toLowerCase(Locale.ROOT);
        List<Expense> filtered = new ArrayList<>();

        for (Expense expense : allExpenses) {
            boolean matchesCategory = selectedCategory == null
                    || selectedCategory.equals(expense.getCategory());
            boolean matchesQuery = queryLower.isEmpty()
                    || expense.getTitle().toLowerCase(Locale.ROOT).contains(queryLower)
                    || expense.getCategory().toLowerCase(Locale.ROOT).contains(queryLower);

            if (matchesCategory && matchesQuery) {
                filtered.add(expense);
            }
        }

        adapter.setData(filtered);
        boolean isEmpty = filtered.isEmpty();
        binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvExpenses.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void confirmDelete(Expense expense) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(
                        R.string.delete_confirm_message,
                        expense.getTitle(),
                        Expense.formatRupiah(expense.getAmount())))
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    db.delete(expense.getId());
                    loadData();
                    Toast.makeText(requireContext(), R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
