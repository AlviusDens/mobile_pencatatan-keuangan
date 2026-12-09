package com.example.catatankos.fragment;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.catatankos.FormActivity;
import com.example.catatankos.MainActivity;
import com.example.catatankos.R;
import com.example.catatankos.adapter.CategorySummaryAdapter;
import com.example.catatankos.adapter.ExpenseAdapter;
import com.example.catatankos.databinding.FragmentDashboardBinding;
import com.example.catatankos.model.CategorySummary;
import com.example.catatankos.model.DatabaseHelper;
import com.example.catatankos.model.Expense;
import com.example.catatankos.model.UserProfile;
import com.example.catatankos.model.UserProfileManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Home dashboard presenting monthly budget progress, quick stats, category breakdown, and recent expenses.
 */
public class DashboardFragment extends Fragment implements ExpenseAdapter.OnExpenseActionListener {

    private static final int RECENT_EXPENSE_LIMIT = 5;

    private FragmentDashboardBinding binding;
    private DatabaseHelper db;
    private UserProfileManager profileManager;
    private CategorySummaryAdapter categoryAdapter;
    private ExpenseAdapter recentAdapter;

    public DashboardFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());
        profileManager = new UserProfileManager(requireContext());

        setupRecyclerViews();
        setupClickListeners();
        // Data dimuat di onResume() agar selalu segar (juga setelah kembali dari FormActivity).
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            loadDashboardData();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupRecyclerViews() {
        categoryAdapter = new CategorySummaryAdapter();
        binding.rvCategorySummary.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategorySummary.setAdapter(categoryAdapter);

        recentAdapter = new ExpenseAdapter(this, false);
        binding.rvRecentExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentExpenses.setAdapter(recentAdapter);
    }

    private void setupClickListeners() {
        binding.headerProfileRow.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_profile);
            }
        });

        binding.btnQuickAdd.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), FormActivity.class);
            startActivity(intent);
        });

        binding.btnSeeAll.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_notes);
            }
        });
    }

    private void loadDashboardData() {
        UserProfile profile = profileManager.getProfile();
        ProfileFragment.bindAvatar(requireContext(), binding.ivAvatar,
                profile.getAvatarIndex(), profile.getPhotoUri());

        binding.tvGreeting.setText(getString(R.string.dashboard_greeting_format, profile.getName()));
        String kosName = profile.getKosName() != null && !profile.getKosName().trim().isEmpty()
                ? profile.getKosName()
                : getString(R.string.dashboard_kos_badge_default);
        binding.tvKosBadge.setText(kosName);

        Date now = new Date();
        String yearMonth = new SimpleDateFormat("yyyy-MM", Locale.US).format(now);
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now);
        String monthLabel = capitalizeFirst(
                new SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("id-ID")).format(now));
        binding.tvMonthLabel.setText(monthLabel);

        long totalMonth = db.getTotalByMonth(yearMonth);
        long todayTotal = db.getTodayTotal(todayDate);
        int monthCount = db.getCountByMonth(yearMonth);

        binding.tvTotalMonth.setText(Expense.formatRupiah(totalMonth));
        binding.tvTodayTotal.setText(Expense.formatRupiah(todayTotal));
        binding.tvTransactionCount.setText(
                getString(R.string.dashboard_transaction_count_format, monthCount));

        bindBudgetProgress(totalMonth, profile.getMonthlyBudget());

        List<CategorySummary> summaries = db.getCategorySummariesByMonth(yearMonth);
        categoryAdapter.setData(summaries, totalMonth);
        boolean hasCategories = !summaries.isEmpty();
        binding.rvCategorySummary.setVisibility(hasCategories ? View.VISIBLE : View.GONE);
        binding.tvEmptyCategory.setVisibility(hasCategories ? View.GONE : View.VISIBLE);

        List<Expense> recentExpenses = db.getRecentExpenses(RECENT_EXPENSE_LIMIT);
        recentAdapter.setData(recentExpenses);
        boolean hasRecent = !recentExpenses.isEmpty();
        binding.rvRecentExpenses.setVisibility(hasRecent ? View.VISIBLE : View.GONE);
        binding.cardEmptyRecent.setVisibility(hasRecent ? View.GONE : View.VISIBLE);
    }

    private void bindBudgetProgress(long totalMonth, long monthlyBudget) {
        if (monthlyBudget <= 0L) {
            binding.progressBudget.setProgress(0);
            binding.progressBudget.setIndicatorColor(
                    ContextCompat.getColor(requireContext(), R.color.white));
            binding.tvBudgetProgress.setText(R.string.dashboard_budget_not_set);
            binding.tvBudgetRemaining.setText("");
            applyStatusPill(R.string.dashboard_status_unset, R.color.status_warn, R.color.status_warn_bg);
            return;
        }

        double ratio = (double) totalMonth / (double) monthlyBudget;
        int rawPercent = (int) Math.round(ratio * 100.0);
        int progressPercent = Math.min(100, Math.max(0, rawPercent));
        binding.progressBudget.setProgress(progressPercent);

        binding.tvBudgetProgress.setText(getString(
                R.string.dashboard_budget_progress_format,
                rawPercent,
                Expense.formatRupiah(monthlyBudget)));

        if (totalMonth > monthlyBudget) {
            long over = totalMonth - monthlyBudget;
            binding.tvBudgetRemaining.setText(
                    getString(R.string.dashboard_budget_over) + ": " + Expense.formatRupiah(over));
            binding.progressBudget.setIndicatorColor(
                    ContextCompat.getColor(requireContext(), R.color.progress_danger));
            applyStatusPill(R.string.dashboard_status_danger, R.color.status_danger, R.color.status_danger_bg);
        } else if (ratio >= 0.80) {
            long remaining = monthlyBudget - totalMonth;
            binding.tvBudgetRemaining.setText(
                    getString(R.string.dashboard_budget_remaining) + ": " + Expense.formatRupiah(remaining));
            binding.progressBudget.setIndicatorColor(
                    ContextCompat.getColor(requireContext(), R.color.progress_warn));
            applyStatusPill(R.string.dashboard_status_warn, R.color.status_warn, R.color.status_warn_bg);
        } else {
            long remaining = monthlyBudget - totalMonth;
            binding.tvBudgetRemaining.setText(
                    getString(R.string.dashboard_budget_remaining) + ": " + Expense.formatRupiah(remaining));
            binding.progressBudget.setIndicatorColor(
                    ContextCompat.getColor(requireContext(), R.color.white));
            applyStatusPill(R.string.dashboard_status_safe, R.color.status_safe, R.color.status_safe_bg);
        }
    }

    private void applyStatusPill(@StringRes int labelRes, @ColorRes int textColorRes, @ColorRes int bgColorRes) {
        binding.tvBudgetStatus.setText(labelRes);
        binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), textColorRes));
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.RECTANGLE);
        pill.setCornerRadius(999f);
        pill.setColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bgColorRes)));
        binding.tvBudgetStatus.setBackground(pill);
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.substring(0, 1).toUpperCase(Locale.forLanguageTag("id-ID")) + text.substring(1);
    }

    @Override
    public void onItemClick(Expense expense) {
        Intent intent = new Intent(requireContext(), FormActivity.class);
        intent.putExtra(ExpenseFormFragment.ARG_EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        // Delete button is hidden on Dashboard recent list.
    }
}
