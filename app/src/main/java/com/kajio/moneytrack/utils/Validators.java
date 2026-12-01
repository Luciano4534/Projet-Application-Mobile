package com.kajio.moneytrack.utils;

import android.util.Patterns;

public final class Validators {
    public static boolean isNameValid(String name) {
        return name != null && name.trim().length() >= 2;
    }

    public static boolean isEmailValid(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isPasswordValid(String password) {
        return password != null && password.length() >= 6;
    }

    private Validators() {
    }
}
