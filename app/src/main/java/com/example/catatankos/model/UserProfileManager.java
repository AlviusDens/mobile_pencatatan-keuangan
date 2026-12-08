package com.example.catatankos.model;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persists and retrieves {@link UserProfile} data in {@link SharedPreferences}.
 */
public class UserProfileManager {

    private static final String PREFS_NAME = "catatankos_profile_prefs";

    private static final String KEY_NAME = "profile_name";
    private static final String KEY_KOS_NAME = "profile_kos_name";
    private static final String KEY_EMAIL = "profile_email";
    private static final String KEY_MONTHLY_BUDGET = "profile_monthly_budget";
    private static final String KEY_AVATAR_INDEX = "profile_avatar_index";
    private static final String KEY_PHOTO_URI = "profile_photo_uri";

    public static final String DEFAULT_NAME = "Mahasiswa Kos";
    public static final String DEFAULT_KOS_NAME = "Kos Harmoni";
    public static final String DEFAULT_EMAIL = "mahasiswa@catatankos.id";
    public static final long DEFAULT_MONTHLY_BUDGET = 1500000L;
    public static final int DEFAULT_AVATAR_INDEX = 0;
    public static final String DEFAULT_PHOTO_URI = "";

    private final SharedPreferences prefs;

    public UserProfileManager(Context context) {
        Context appContext = context.getApplicationContext();
        Context target = appContext != null ? appContext : context;
        this.prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public UserProfile getProfile() {
        String name = prefs.getString(KEY_NAME, DEFAULT_NAME);
        String kosName = prefs.getString(KEY_KOS_NAME, DEFAULT_KOS_NAME);
        String email = prefs.getString(KEY_EMAIL, DEFAULT_EMAIL);
        long monthlyBudget = prefs.getLong(KEY_MONTHLY_BUDGET, DEFAULT_MONTHLY_BUDGET);
        int avatarIndex = prefs.getInt(KEY_AVATAR_INDEX, DEFAULT_AVATAR_INDEX);
        String photoUri = prefs.getString(KEY_PHOTO_URI, DEFAULT_PHOTO_URI);

        return new UserProfile(
                name != null && !name.trim().isEmpty() ? name : DEFAULT_NAME,
                kosName != null && !kosName.trim().isEmpty() ? kosName : DEFAULT_KOS_NAME,
                email != null && !email.trim().isEmpty() ? email : DEFAULT_EMAIL,
                monthlyBudget >= 0 ? monthlyBudget : DEFAULT_MONTHLY_BUDGET,
                avatarIndex,
                photoUri != null ? photoUri : DEFAULT_PHOTO_URI
        );
    }

    public void saveProfile(UserProfile profile) {
        if (profile == null) {
            return;
        }
        String name = profile.getName() != null && !profile.getName().trim().isEmpty()
                ? profile.getName().trim()
                : DEFAULT_NAME;
        String kosName = profile.getKosName() != null && !profile.getKosName().trim().isEmpty()
                ? profile.getKosName().trim()
                : DEFAULT_KOS_NAME;
        String email = profile.getEmail() != null && !profile.getEmail().trim().isEmpty()
                ? profile.getEmail().trim()
                : DEFAULT_EMAIL;
        long budget = Math.max(0L, profile.getMonthlyBudget());
        int avatarIndex = (profile.getAvatarIndex() < 0 || profile.getAvatarIndex() > 3)
                ? DEFAULT_AVATAR_INDEX
                : profile.getAvatarIndex();
        String photoUri = profile.getPhotoUri() != null ? profile.getPhotoUri().trim() : DEFAULT_PHOTO_URI;

        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_KOS_NAME, kosName)
                .putString(KEY_EMAIL, email)
                .putLong(KEY_MONTHLY_BUDGET, budget)
                .putInt(KEY_AVATAR_INDEX, avatarIndex)
                .putString(KEY_PHOTO_URI, photoUri)
                .apply();
    }
}
