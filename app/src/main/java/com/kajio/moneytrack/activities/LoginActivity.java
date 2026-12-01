package com.kajio.moneytrack.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.services.AuthService;
import com.kajio.moneytrack.utils.NetworkUtils;
import com.kajio.moneytrack.utils.Validators;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private TextView textError;
    private ProgressBar progress;
    private MaterialButton buttonLogin;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editEmail = findViewById(R.id.editLoginEmail);
        editPassword = findViewById(R.id.editLoginPassword);
        textError = findViewById(R.id.textLoginError);
        progress = findViewById(R.id.progressLogin);
        buttonLogin = findViewById(R.id.buttonLogin);
        authService = new AuthService();

        if (authService.getCurrentUser() != null) {
            goToMain();
            return;
        }

        buttonLogin.setOnClickListener(view -> attemptLogin());
        findViewById(R.id.buttonGoRegister).setOnClickListener(
                view -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = editEmail.getText() == null ? "" : editEmail.getText().toString().trim();
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString();
        textError.setVisibility(View.GONE);

        if (!Validators.isEmailValid(email)) {
            showError(getString(R.string.error_email));
            return;
        }
        if (!Validators.isPasswordValid(password)) {
            showError(getString(R.string.error_password));
            return;
        }
        if (!NetworkUtils.isConnected(this)) {
            showError(getString(R.string.error_network));
            return;
        }

        setLoading(true);
        authService.login(email, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                goToMain();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message);
            }
        });
    }

    private void showError(String message) {
        textError.setText(message);
        textError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonLogin.setEnabled(!loading);
        editEmail.setEnabled(!loading);
        editPassword.setEnabled(!loading);
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
