package com.example.catatankos.fragment;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.catatankos.R;
import com.example.catatankos.databinding.FragmentProfileBinding;
import com.example.catatankos.model.DatabaseHelper;
import com.example.catatankos.model.Expense;
import com.example.catatankos.model.UserProfile;
import com.example.catatankos.model.UserProfileManager;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.shape.RelativeCornerSize;
import com.google.android.material.shape.ShapeAppearanceModel;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Profile and monthly budget configuration screen with preset avatars and gallery photo support.
 */
public class ProfileFragment extends Fragment {

    private static final String KEY_AVATAR_INDEX = "state_avatar_index";
    private static final String KEY_PHOTO_URI = "state_photo_uri";

    private FragmentProfileBinding binding;
    private UserProfileManager profileManager;
    private DatabaseHelper db;

    private int selectedAvatarIndex = UserProfileManager.DEFAULT_AVATAR_INDEX;
    private String selectedPhotoUri = UserProfileManager.DEFAULT_PHOTO_URI;

    private final ActivityResultLauncher<String[]> galleryPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null || getContext() == null) {
                    return;
                }
                try {
                    requireContext().getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException | UnsupportedOperationException ignored) {
                    // Some document providers do not grant persistable permissions.
                }
                selectedPhotoUri = uri.toString();
                if (binding != null) {
                    refreshAvatarPreview();
                }
            });

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        profileManager = new UserProfileManager(requireContext());
        db = new DatabaseHelper(requireContext());

        applyCircularShapesToPresets();
        populateProfileForm(savedInstanceState);
        setupListeners();
        refreshMonthlyStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            refreshMonthlyStats();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_AVATAR_INDEX, selectedAvatarIndex);
        outState.putString(KEY_PHOTO_URI, selectedPhotoUri);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void applyCircularShapesToPresets() {
        ShapeAppearanceModel circle = createCircleShape();
        binding.ivPreset1.setShapeAppearanceModel(circle);
        binding.ivPreset2.setShapeAppearanceModel(circle);
        binding.ivPreset3.setShapeAppearanceModel(circle);
        binding.ivPreset4.setShapeAppearanceModel(circle);
    }

    private void populateProfileForm(@Nullable Bundle savedInstanceState) {
        UserProfile profile = profileManager.getProfile();
        if (savedInstanceState != null) {
            selectedAvatarIndex = savedInstanceState.getInt(KEY_AVATAR_INDEX, profile.getAvatarIndex());
            selectedPhotoUri = savedInstanceState.getString(KEY_PHOTO_URI, profile.getPhotoUri());
        } else {
            selectedAvatarIndex = profile.getAvatarIndex();
            selectedPhotoUri = profile.getPhotoUri();
        }

        binding.etName.setText(profile.getName());
        binding.etKosName.setText(profile.getKosName());
        binding.etEmail.setText(profile.getEmail());
        binding.etBudget.setText(String.valueOf(profile.getMonthlyBudget()));

        updateHeaderIdentity(profile.getName(), profile.getKosName(), profile.getEmail());
        refreshAvatarPreview();
    }

    private void setupListeners() {
        ShapeableImageView[] presets = new ShapeableImageView[]{
                binding.ivPreset1, binding.ivPreset2, binding.ivPreset3, binding.ivPreset4
        };
        for (int i = 0; i < presets.length; i++) {
            final int index = i;
            presets[i].setOnClickListener(v -> {
                selectedAvatarIndex = index;
                selectedPhotoUri = "";
                refreshAvatarPreview();
            });
        }

        binding.btnChooseGallery.setOnClickListener(v ->
                galleryPickerLauncher.launch(new String[]{"image/*"}));

        binding.btnRemovePhoto.setOnClickListener(v -> {
            selectedPhotoUri = "";
            refreshAvatarPreview();
        });

        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void refreshAvatarPreview() {
        bindAvatar(requireContext(), binding.ivProfileAvatar, selectedAvatarIndex, selectedPhotoUri);

        boolean hasCustomPhoto = selectedPhotoUri != null && !selectedPhotoUri.trim().isEmpty();
        binding.btnRemovePhoto.setVisibility(hasCustomPhoto ? View.VISIBLE : View.GONE);

        ShapeableImageView[] presets = new ShapeableImageView[]{
                binding.ivPreset1, binding.ivPreset2, binding.ivPreset3, binding.ivPreset4
        };
        int selectedStrokeColor = ContextCompat.getColor(requireContext(), R.color.primary_adaptive);
        int defaultStrokeColor = ContextCompat.getColor(requireContext(), R.color.outline);
        float selectedStrokeWidth = dpToPx(3);
        float defaultStrokeWidth = dpToPx(1);

        for (int i = 0; i < presets.length; i++) {
            boolean isSelected = !hasCustomPhoto && i == selectedAvatarIndex;
            presets[i].setStrokeColor(android.content.res.ColorStateList.valueOf(
                    isSelected ? selectedStrokeColor : defaultStrokeColor));
            presets[i].setStrokeWidth(isSelected ? selectedStrokeWidth : defaultStrokeWidth);
            presets[i].setAlpha(isSelected || !hasCustomPhoto ? 1.0f : 0.72f);
        }
    }

    private void refreshMonthlyStats() {
        String yearMonth = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        long totalMonth = db.getTotalByMonth(yearMonth);
        int countMonth = db.getCountByMonth(yearMonth);

        binding.tvStatsTotal.setText(Expense.formatRupiah(totalMonth));
        binding.tvStatsCount.setText(
                getString(R.string.dashboard_transaction_count_format, countMonth));
    }

    private void saveProfile() {
        binding.tilName.setError(null);
        binding.tilBudget.setError(null);

        String name = binding.etName.getText() != null
                ? binding.etName.getText().toString().trim()
                : "";
        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.profile_error_name));
            binding.etName.requestFocus();
            return;
        }

        String budgetText = binding.etBudget.getText() != null
                ? binding.etBudget.getText().toString().trim()
                : "";
        long budget = 0L;
        if (!budgetText.isEmpty()) {
            try {
                budget = Long.parseLong(budgetText);
            } catch (NumberFormatException ignored) {
                budget = 0L;
            }
        }
        if (budget <= 0L) {
            binding.tilBudget.setError(getString(R.string.profile_error_budget));
            binding.etBudget.requestFocus();
            return;
        }

        String kosName = binding.etKosName.getText() != null
                ? binding.etKosName.getText().toString().trim()
                : "";
        if (kosName.isEmpty()) {
            kosName = UserProfileManager.DEFAULT_KOS_NAME;
        }

        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim()
                : "";
        if (email.isEmpty()) {
            email = UserProfileManager.DEFAULT_EMAIL;
        }

        UserProfile updated = new UserProfile(
                name,
                kosName,
                email,
                budget,
                selectedAvatarIndex,
                selectedPhotoUri
        );
        profileManager.saveProfile(updated);

        UserProfile persisted = profileManager.getProfile();
        updateHeaderIdentity(persisted.getName(), persisted.getKosName(), persisted.getEmail());
        Toast.makeText(requireContext(), R.string.profile_msg_saved, Toast.LENGTH_SHORT).show();
    }

    private void updateHeaderIdentity(String name, String kosName, String email) {
        binding.tvDisplayName.setText(name);
        binding.tvDisplayKos.setText(kosName);
        binding.tvDisplayEmail.setText(email);
    }

    private float dpToPx(int dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private static ShapeAppearanceModel createCircleShape() {
        return ShapeAppearanceModel.builder()
                .setAllCornerSizes(new RelativeCornerSize(0.5f))
                .build();
    }

    /**
     * Loads a user's custom photo URI or preset avatar drawable into a circular {@link ShapeableImageView}.
     */
    public static void bindAvatar(@NonNull Context context,
                                  @NonNull ShapeableImageView imageView,
                                  int avatarIndex,
                                  @Nullable String photoUri) {
        imageView.setShapeAppearanceModel(createCircleShape());

        if (photoUri != null && !photoUri.trim().isEmpty()) {
            try {
                Uri uri = Uri.parse(photoUri);
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is != null) {
                        imageView.setImageURI(null);
                        imageView.setImageURI(uri);
                        return;
                    }
                }
            } catch (Exception | OutOfMemoryError ignored) {
                // Fall back to preset avatar drawable when URI is missing or unreadable.
            }
        }

        imageView.setImageResource(getPresetAvatarRes(avatarIndex));
    }

    @DrawableRes
    private static int getPresetAvatarRes(int avatarIndex) {
        switch (avatarIndex) {
            case 1:
                return R.drawable.ic_avatar_2;
            case 2:
                return R.drawable.ic_avatar_3;
            case 3:
                return R.drawable.ic_avatar_4;
            case 0:
            default:
                return R.drawable.ic_avatar_1;
        }
    }
}
