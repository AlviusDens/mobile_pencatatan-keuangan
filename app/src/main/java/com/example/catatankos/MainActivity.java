package com.example.catatankos;

import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.catatankos.databinding.ActivityMainBinding;
import com.example.catatankos.fragment.DashboardFragment;
import com.example.catatankos.fragment.ExpenseListFragment;
import com.example.catatankos.fragment.ProfileFragment;

/**
 * Root activity hosting the 3-tab BottomNavigationView (Dashboard, Catatan, Profil).
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_SELECTED_TAB = "selected_tab";

    private ActivityMainBinding binding;
    private int selectedTabId = R.id.nav_dashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        applySystemBarInsets();

        if (savedInstanceState != null) {
            selectedTabId = savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_dashboard);
        }

        setupBottomNavigation();

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_dashboard);
        } else {
            binding.bottomNav.setSelectedItemId(selectedTabId);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, selectedTabId);
    }

    /**
     * Allows child fragments to switch the active bottom navigation tab cleanly.
     *
     * @param menuItemId One of {@code R.id.nav_dashboard}, {@code R.id.nav_notes}, or {@code R.id.nav_profile}.
     */
    public void switchToTab(@IdRes int menuItemId) {
        if (binding != null) {
            binding.bottomNav.setSelectedItemId(menuItemId);
        }
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.fragmentContainer, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> showFragmentForTab(item.getItemId()));
        binding.bottomNav.setOnItemReselectedListener(item -> {
            // Keep current fragment instance on reselect.
        });
    }

    private boolean showFragmentForTab(@IdRes int itemId) {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (selectedTabId == itemId && current != null) {
            return true;
        }

        Fragment target;
        String tag;
        if (itemId == R.id.nav_dashboard) {
            target = new DashboardFragment();
            tag = "tab_dashboard";
        } else if (itemId == R.id.nav_notes) {
            target = new ExpenseListFragment();
            tag = "tab_notes";
        } else if (itemId == R.id.nav_profile) {
            target = new ProfileFragment();
            tag = "tab_profile";
        } else {
            return false;
        }

        selectedTabId = itemId;
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, target, tag)
                .commit();
        return true;
    }
}
