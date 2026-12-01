package com.kajio.moneytrack.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.base.BaseNavActivity;
import com.kajio.moneytrack.services.AuthService;

public class ProfileActivity extends BaseNavActivity {
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authService = new AuthService();
        FirebaseUser user = authService.getCurrentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        String name = user.getDisplayName();
        if (name == null || name.isEmpty()) {
            name = user.getEmail();
        }
        if (name == null || name.isEmpty()) {
            name = getString(R.string.profile_not_connected);
        }

        TextView welcome = findViewById(R.id.textProfileWelcome);
        TextView email = findViewById(R.id.textProfileEmail);
        welcome.setText(getString(R.string.profile_welcome, name));
        email.setText(user.getEmail());

        MaterialButton logout = findViewById(R.id.buttonLogout);
        logout.setOnClickListener(view -> {
            authService.logout();
            goToLogin();
        });
    }

    @Override
    protected int getSelectedNavItem() {
        return R.id.nav_profile;
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
