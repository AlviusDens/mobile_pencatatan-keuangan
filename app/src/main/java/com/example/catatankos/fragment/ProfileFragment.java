package com.example.catatankos.fragment;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.Fragment;

import com.example.catatankos.R;
import com.example.catatankos.databinding.FragmentProfileBinding;
import com.example.catatankos.model.UserProfile;
import com.example.catatankos.model.UserProfileManager;
import com.example.catatankos.util.RupiahTextWatcher;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Profil pengguna: foto (galeri) atau avatar bawaan, nama, nama kos, dan anggaran bulanan.
 */
public class ProfileFragment extends Fragment {

    private static final int[] AVATAR_COLORS = {
            Color.parseColor("#6366F1"),
            Color.parseColor("#EC4899"),
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#0EA5E9"),
            Color.parseColor("#EF4444")
    };
    private static final int MAX_PHOTO_PX = 512;

    private FragmentProfileBinding binding;
    private UserProfileManager profileManager;
    private int selectedAvatar;
    @Nullable
    private String photoUri;
    @Nullable
    private String savedPhotoUri;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onImagePicked);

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
        UserProfile profile = profileManager.getProfile();
        selectedAvatar = profile.getAvatarIndex();
        photoUri = profile.getPhotoUri();
        savedPhotoUri = profile.getPhotoUri();

        binding.etName.setText(profile.getName());
        binding.etKosName.setText(profile.getKosName());
        binding.etBudget.addTextChangedListener(new RupiahTextWatcher());
        if (profile.getMonthlyBudget() > 0) {
            binding.etBudget.setText(String.valueOf(profile.getMonthlyBudget()));
        }

        buildAvatarOptions();
        refreshAvatar();

        binding.btnChangePhoto.setOnClickListener(v -> pickImage.launch("image/*"));
        binding.ivAvatar.setOnClickListener(v -> pickImage.launch("image/*"));
        binding.btnSaveProfile.setOnClickListener(v -> save());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ------------------------------------------------------------------ Avatar

    /**
     * Menampilkan foto profil jika ada; jika tidak, avatar bawaan berwarna.
     * Dipakai juga oleh {@link DashboardFragment}.
     */
    public static void bindAvatar(@NonNull Context context,
                                  @NonNull ImageView target,
                                  int avatarIndex,
                                  @Nullable String photoUri) {
        if (photoUri != null && !photoUri.isEmpty()) {
            String path = Uri.parse(photoUri).getPath();
            if (path != null && new File(path).exists()) {
                target.setImageURI(Uri.parse(photoUri));
                return;
            }
        }
        target.setImageDrawable(avatarDrawable(context, avatarIndex, false));
    }

    private static Drawable avatarDrawable(Context context, int index, boolean selected) {
        int count = AVATAR_COLORS.length;
        int color = AVATAR_COLORS[((index % count) + count) % count];

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        if (selected) {
            circle.setStroke(dp(context, 3), ContextCompat.getColor(context, R.color.primary_adaptive));
        }

        Drawable icon = ContextCompat.getDrawable(context, R.drawable.ic_person);
        if (icon == null) {
            return circle;
        }
        Drawable tinted = DrawableCompat.wrap(icon.mutate());
        DrawableCompat.setTint(tinted, Color.WHITE);
        int inset = dp(context, 14);
        return new LayerDrawable(new Drawable[]{circle, new InsetDrawable(tinted, inset)});
    }

    private void buildAvatarOptions() {
        LinearLayout container = binding.layoutAvatarOptions;
        container.removeAllViews();
        for (int i = 0; i < AVATAR_COLORS.length; i++) {
            final int index = i;
            ImageView option = new ImageView(requireContext());
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(dp(requireContext(), 56), dp(requireContext(), 56));
            params.setMarginEnd(dp(requireContext(), 12));
            option.setLayoutParams(params);
            option.setScaleType(ImageView.ScaleType.FIT_XY);
            option.setContentDescription(getString(R.string.cd_avatar_option, index + 1));
            option.setOnClickListener(v -> {
                selectedAvatar = index;
                photoUri = null; // memilih avatar bawaan menggantikan foto
                refreshAvatar();
            });
            container.addView(option);
        }
    }

    private void refreshAvatar() {
        if (binding == null) {
            return;
        }
        bindAvatar(requireContext(), binding.ivAvatar, selectedAvatar, photoUri);
        LinearLayout container = binding.layoutAvatarOptions;
        for (int i = 0; i < container.getChildCount(); i++) {
            ImageView option = (ImageView) container.getChildAt(i);
            boolean selected = photoUri == null && i == selectedAvatar;
            option.setImageDrawable(avatarDrawable(requireContext(), i, selected));
        }
    }

    // ------------------------------------------------------------------ Foto

    private void onImagePicked(@Nullable Uri uri) {
        if (uri == null || binding == null) {
            return;
        }
        String stored = copyAvatarToInternalStorage(uri);
        if (stored == null) {
            Toast.makeText(requireContext(), R.string.msg_photo_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        if (photoUri != null && !photoUri.equals(savedPhotoUri)) {
            deleteStoredPhoto(photoUri); // buang pilihan sebelumnya yang belum disimpan
        }
        photoUri = stored;
        refreshAvatar();
    }

    /**
     * Mengecilkan foto (maks {@value #MAX_PHOTO_PX}px), memperbaiki rotasi EXIF, lalu menyimpannya
     * di penyimpanan internal aplikasi sehingga tidak bergantung pada izin akses galeri.
     */
    @Nullable
    private String copyAvatarToInternalStorage(@NonNull Uri source) {
        Context context = requireContext();
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }

            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= MAX_PHOTO_PX
                    && bounds.outHeight / (sample * 2) >= MAX_PHOTO_PX) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;

            Bitmap bitmap;
            try (InputStream in = context.getContentResolver().openInputStream(source)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            if (bitmap == null) {
                return null;
            }

            int rotation = readRotation(source);
            if (rotation != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotation);
                Bitmap rotated = Bitmap.createBitmap(
                        bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                if (rotated != bitmap) {
                    bitmap.recycle();
                    bitmap = rotated;
                }
            }

            File out = new File(context.getFilesDir(), "avatar_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            }
            bitmap.recycle();
            return Uri.fromFile(out).toString();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private int readRotation(@NonNull Uri uri) {
        try (InputStream in = requireContext().getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return 0;
            }
            ExifInterface exif = new ExifInterface(in);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (IOException | RuntimeException e) {
            return 0;
        }
    }

    private static void deleteStoredPhoto(@Nullable String storedUri) {
        if (storedUri == null) {
            return;
        }
        String path = Uri.parse(storedUri).getPath();
        if (path != null) {
            //noinspection ResultOfMethodCallIgnored
            new File(path).delete();
        }
    }

    // ------------------------------------------------------------------ Simpan

    private void save() {
        binding.tilName.setError(null);

        String name = binding.etName.getText() != null
                ? binding.etName.getText().toString().trim()
                : "";
        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.profile_error_name_empty));
            return;
        }
        String kosName = binding.etKosName.getText() != null
                ? binding.etKosName.getText().toString().trim()
                : "";
        long budget = RupiahTextWatcher.parse(binding.etBudget.getText());

        profileManager.saveProfile(new UserProfile(name, kosName, budget, selectedAvatar, photoUri));

        if (savedPhotoUri != null && !savedPhotoUri.equals(photoUri)) {
            deleteStoredPhoto(savedPhotoUri); // foto lama sudah tidak dipakai
        }
        savedPhotoUri = photoUri;

        hideKeyboard();
        Toast.makeText(requireContext(), R.string.msg_profile_saved, Toast.LENGTH_SHORT).show();
    }

    private void hideKeyboard() {
        InputMethodManager imm = ContextCompat.getSystemService(requireContext(), InputMethodManager.class);
        View focused = binding.getRoot().findFocus();
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        }
        if (focused != null) {
            focused.clearFocus();
        }
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
