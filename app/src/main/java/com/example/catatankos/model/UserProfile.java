package com.example.catatankos.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Profil pengguna: nama, nama kos, anggaran bulanan, serta foto/avatar. */
public class UserProfile {

    private final String name;
    private final String kosName;
    private final long monthlyBudget;
    private final int avatarIndex;
    @Nullable
    private final String photoUri;

    public UserProfile(@NonNull String name,
                       @Nullable String kosName,
                       long monthlyBudget,
                       int avatarIndex,
                       @Nullable String photoUri) {
        this.name = name;
        this.kosName = kosName;
        this.monthlyBudget = monthlyBudget;
        this.avatarIndex = avatarIndex;
        this.photoUri = photoUri;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @Nullable
    public String getKosName() {
        return kosName;
    }

    public long getMonthlyBudget() {
        return monthlyBudget;
    }

    public int getAvatarIndex() {
        return avatarIndex;
    }

    @Nullable
    public String getPhotoUri() {
        return photoUri;
    }
}
