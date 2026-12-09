package com.example.catatankos;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.catatankos.databinding.ActivityMainBinding;
import com.example.catatankos.fragment.DashboardFragment;
import com.example.catatankos.fragment.ExpenseListFragment;
import com.example.catatankos.fragment.ProfileFragment;

/**
 * Host utama dengan 3 tab bottom navigation: Dashboard, Catatan, dan Profil.
 * Tiap tab adalah Fragment yang diganti lewat {@link #showTab(int)}.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private int currentTabId = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Edge-to-edge (wajib di Android 15+): beri ruang untuk status bar di atas
        // dan gesture/navigation bar di bawah bottom navigation.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNav.setPadding(0, 0, 0, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_dashboard);
        } else {
            currentTabId = binding.bottomNav.getSelectedItemId();
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.bottomNav.getSelectedItemId() != R.id.nav_dashboard) {
                    binding.bottomNav.setSelectedItemId(R.id.nav_dashboard);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    /** Dipanggil fragment untuk berpindah tab, mis. dari Dashboard ke tab Catatan. */
    public void switchToTab(@IdRes int itemId) {
        binding.bottomNav.setSelectedItemId(itemId);
    }

    private void showTab(@IdRes int itemId) {
        if (itemId == currentTabId) {
            return;
        }
        Fragment fragment = createFragment(itemId);
        if (fragment == null) {
            return;
        }
        currentTabId = itemId;
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Nullable
    private Fragment createFragment(@IdRes int itemId) {
        if (itemId == R.id.nav_dashboard) {
            return new DashboardFragment();
        } else if (itemId == R.id.nav_notes) {
            return new ExpenseListFragment();
        } else if (itemId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return null;
    }
}
