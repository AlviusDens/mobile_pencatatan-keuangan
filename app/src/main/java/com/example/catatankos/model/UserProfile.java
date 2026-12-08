package com.example.catatankos.model;

/**
 * Immutable user profile model for resident identity, monthly budget, and avatar selection.
 */
public class UserProfile {
    private final String name;
    private final String kosName;
    private final String email;
    private final long monthlyBudget;
    private final int avatarIndex;
    private final String photoUri;

    public UserProfile(String name,
                       String kosName,
                       String email,
                       long monthlyBudget,
                       int avatarIndex,
                       String photoUri) {
        this.name = name;
        this.kosName = kosName;
        this.email = email;
        this.monthlyBudget = monthlyBudget;
        this.avatarIndex = (avatarIndex < 0 || avatarIndex > 3) ? 0 : avatarIndex;
        this.photoUri = photoUri != null ? photoUri : "";
    }

    public String getName() {
        return name;
    }

    public String getKosName() {
        return kosName;
    }

    public String getEmail() {
        return email;
    }

    public long getMonthlyBudget() {
        return monthlyBudget;
    }

    public int getAvatarIndex() {
        return avatarIndex;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public boolean hasCustomPhoto() {
        return photoUri != null && !photoUri.trim().isEmpty();
    }
}
