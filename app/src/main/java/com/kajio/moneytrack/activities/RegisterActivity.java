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

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText editName;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private TextInputEditText editConfirm;
    private TextView textError;
    private ProgressBar progress;
    private MaterialButton buttonRegister;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editName = findViewById(R.id.editRegisterName);
        editEmail = findViewById(R.id.editRegisterEmail);
        editPassword = findViewById(R.id.editRegisterPassword);
        editConfirm = findViewById(R.id.editRegisterConfirm);
        textError = findViewById(R.id.textRegisterError);
        progress = findViewById(R.id.progressRegister);
        buttonRegister = findViewById(R.id.buttonRegister);
        authService = new AuthService();

        buttonRegister.setOnClickListener(view -> attemptRegister());
        findViewById(R.id.buttonGoLogin).setOnClickListener(
                view -> startActivity(new Intent(this, LoginActivity.class)));
    }

    private void attemptRegister() {
        String nom = editName.getText() == null ? "" : editName.getText().toString().trim();
        String email = editEmail.getText() == null ? "" : editEmail.getText().toString().trim();
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString();
        String confirm = editConfirm.getText() == null ? "" : editConfirm.getText().toString();
        textError.setVisibility(View.GONE);

        if (!Validators.isNameValid(nom)) {
            showError(getString(R.string.error_nom));
            return;
        }
        if (!Validators.isEmailValid(email)) {
            showError(getString(R.string.error_email));
            return;
        }
        if (!Validators.isPasswordValid(password)) {
            showError(getString(R.string.error_password));
            return;
        }
        if (!password.equals(confirm)) {
            showError(getString(R.string.error_confirm_password));
            return;
        }
        if (!NetworkUtils.isConnected(this)) {
            showError(getString(R.string.error_network));
            return;
        }

        setLoading(true);
        authService.register(nom, email, password, new AuthService.AuthCallback() {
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
        buttonRegister.setEnabled(!loading);
        editName.setEnabled(!loading);
        editEmail.setEnabled(!loading);
        editPassword.setEnabled(!loading);
        editConfirm.setEnabled(!loading);
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
