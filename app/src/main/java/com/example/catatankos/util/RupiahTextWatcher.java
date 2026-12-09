package com.example.catatankos.util;

import android.text.Editable;
import android.text.TextWatcher;

import androidx.annotation.Nullable;

/**
 * Memformat angka menjadi pemisah ribuan titik saat diketik (1500000 -> 1.500.000).
 * Pasangkan dengan {@code android:inputType="number"} dan {@code android:digits="0123456789."}.
 */
public class RupiahTextWatcher implements TextWatcher {

    private static final int MAX_DIGITS = 12;

    private boolean updating;

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // No action needed
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // No action needed
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (updating) {
            return;
        }
        updating = true;
        String digits = s.toString().replaceAll("[^0-9]", "");
        if (digits.length() > MAX_DIGITS) {
            digits = digits.substring(0, MAX_DIGITS);
        }
        StringBuilder formatted = new StringBuilder(digits);
        for (int i = formatted.length() - 3; i > 0; i -= 3) {
            formatted.insert(i, '.');
        }
        s.replace(0, s.length(), formatted.toString());
        updating = false;
    }

    /** Mengubah teks berformat ("1.500.000") menjadi angka; 0 jika kosong/tidak valid. */
    public static long parse(@Nullable CharSequence text) {
        if (text == null) {
            return 0L;
        }
        String digits = text.toString().replaceAll("[^0-9]", "");
        if (digits.isEmpty() || digits.length() > MAX_DIGITS) {
            return 0L;
        }
        return Long.parseLong(digits);
    }
}
