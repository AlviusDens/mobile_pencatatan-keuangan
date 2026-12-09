package com.example.catatankos.model;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.example.catatankos.R;

/** Menyimpan dan membaca {@link UserProfile} dari SharedPreferences. */
public class UserProfileManager {

    private static final String PREFS_NAME = "catatan_kos_profile";
    private static final String KEY_NAME = "name";
    private static final String KEY_KOS_NAME = "kos_name";
    private static final String KEY_BUDGET = "monthly_budget";
    private static final String KEY_AVATAR = "avatar_index";
    private static final String KEY_PHOTO = "photo_uri";

    private final Context appContext;
    private final SharedPreferences prefs;

    public UserProfileManager(@NonNull Context context) {
        appContext = context.getApplicationContext();
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull
    public UserProfile getProfile() {
        String name = prefs.getString(KEY_NAME, null);
        if (name == null || name.trim().isEmpty()) {
            name = appContext.getString(R.string.profile_default_name);
        }
        return new UserProfile(
                name,
                prefs.getString(KEY_KOS_NAME, ""),
                prefs.getLong(KEY_BUDGET, 0L),
                prefs.getInt(KEY_AVATAR, 0),
                prefs.getString(KEY_PHOTO, null));
    }

    public void saveProfile(@NonNull UserProfile profile) {
        prefs.edit()
                .putString(KEY_NAME, profile.getName())
                .putString(KEY_KOS_NAME, profile.getKosName())
                .putLong(KEY_BUDGET, profile.getMonthlyBudget())
                .putInt(KEY_AVATAR, profile.getAvatarIndex())
                .putString(KEY_PHOTO, profile.getPhotoUri())
                .apply();
    }
}
