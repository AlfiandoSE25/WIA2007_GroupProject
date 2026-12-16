package com.um.earthguardianum.modules.m1_auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.um.earthguardianum.MainActivity;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.services.FirebaseService;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvGoRegister, tvForgotPassword;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseService.getInstance().getAuth();

        // Auto-redirect jika user sudah login dan email sudah terverifikasi
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.isEmailVerified()) {
            navigateToMain();
            return;
        }

        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);
        tvGoRegister = findViewById(R.id.tv_go_register);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        progressBar = findViewById(R.id.progress_login);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterOnboardingActivity.class)));
        tvForgotPassword.setOnClickListener(v -> showResetPasswordDialog());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        // Refresh status verifikasi terbaru dari server Firebase
                        user.reload().addOnCompleteListener(reloadTask -> {
                            setLoading(false);
                            if (user.isEmailVerified()) {
                                Toast.makeText(this, "Welcome back to EarthGuardian UM!", Toast.LENGTH_SHORT).show();
                                navigateToMain();
                            } else {
                                showUnverifiedEmailDialog(user);
                                mAuth.signOut();
                            }
                        });
                    } else {
                        setLoading(false);
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showUnverifiedEmailDialog(FirebaseUser user) {
        new AlertDialog.Builder(this)
                .setTitle("Email Not Verified")
                .setMessage("Please verify your email address (" + user.getEmail()
                        + ") via the link sent to your inbox/spam folder before logging in.")
                .setPositiveButton("Resend Verification Link", (dialog, which) -> {
                    user.sendEmailVerification()
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this, "Verification email resent! Check inbox/spam.", Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed to resend: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("OK", null)
                .show();
    }

    private void showResetPasswordDialog() {
        String prefillEmail = etEmail.getText().toString().trim();
        final EditText inputEmail = new EditText(this);
        inputEmail.setHint("Enter your registered email");
        inputEmail.setText(prefillEmail);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        inputEmail.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("We will send a password reset link to your email.")
                .setView(inputEmail)
                .setPositiveButton("Send Link", (dialog, which) -> {
                    String targetEmail = inputEmail.getText().toString().trim();
                    if (TextUtils.isEmpty(targetEmail) || !Patterns.EMAIL_ADDRESS.matcher(targetEmail).matches()) {
                        Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    mAuth.sendPasswordResetEmail(targetEmail)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this, "Password reset link sent to " + targetEmail, Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
