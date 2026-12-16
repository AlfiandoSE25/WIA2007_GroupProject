package com.um.earthguardianum.modules.m1_auth;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.User;
import com.um.earthguardianum.core.services.FirebaseService;

public class RegisterOnboardingActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private TextView tvPasswordRuleHint, tvBackToLogin;
    private Spinner spinnerFaculty, spinnerLiving;
    private MaterialButton btnRegister;
    private ProgressBar progressBar;

    private FirebaseService firebaseService;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        firebaseService = FirebaseService.getInstance();
        mAuth = firebaseService.getAuth();

        etFullName = findViewById(R.id.et_reg_name);
        etEmail = findViewById(R.id.et_reg_email);
        etPassword = findViewById(R.id.et_reg_password);
        etConfirmPassword = findViewById(R.id.et_reg_confirm_password);
        tvPasswordRuleHint = findViewById(R.id.tv_password_rule_hint);
        spinnerFaculty = findViewById(R.id.spinner_reg_faculty);
        spinnerLiving = findViewById(R.id.spinner_reg_living);
        btnRegister = findViewById(R.id.btn_complete_registration);
        tvBackToLogin = findViewById(R.id.tv_back_to_login);
        progressBar = findViewById(R.id.progress_register);

        setupSpinners();
        setupPasswordWatcher();

        btnRegister.setOnClickListener(v -> registerNewStudent());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> facultyAdapter = ArrayAdapter.createFromResource(
                this, R.array.um_faculties, android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(facultyAdapter);

        ArrayAdapter<CharSequence> livingAdapter = ArrayAdapter.createFromResource(
                this, R.array.um_living_arrangements, android.R.layout.simple_spinner_dropdown_item);
        spinnerLiving.setAdapter(livingAdapter);
    }

    private void setupPasswordWatcher() {
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String pwd = s.toString();
                if (isStrongPassword(pwd)) {
                    tvPasswordRuleHint.setText("✅ Strong password accepted");
                    tvPasswordRuleHint.setTextColor(ContextCompat.getColor(
                            RegisterOnboardingActivity.this, R.color.eco_primary));
                } else {
                    tvPasswordRuleHint.setText("Password must be at least 8 characters with uppercase, lowercase, and a number.");
                    tvPasswordRuleHint.setTextColor(ContextCompat.getColor(
                            RegisterOnboardingActivity.this, R.color.eco_text_muted));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }

    private void registerNewStudent() {
        String name = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String faculty = spinnerFaculty.getSelectedItem().toString();
        String livingStatus = spinnerLiving.getSelectedItem().toString();

        if (TextUtils.isEmpty(name)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address (e.g., Gmail or UM email)");
            etEmail.requestFocus();
            return;
        }

        if (!isStrongPassword(password)) {
            etPassword.setError("Minimum 8 chars with uppercase, lowercase, and number");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        setLoading(true);
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser fbUser = authResult.getUser();
                    if (fbUser == null) {
                        setLoading(false);
                        return;
                    }

                    String uid = fbUser.getUid();
                    User newUser = new User(uid, name, email, faculty, livingStatus, 0, 0.0);

                    // 1. Simpan profil user ke Firestore
                    firebaseService.getUserRef(uid).set(newUser)
                            .addOnSuccessListener(unused -> {
                                // 2. Kirim link verifikasi email
                                fbUser.sendEmailVerification()
                                        .addOnCompleteListener(verifyTask -> {
                                            setLoading(false);
                                            mAuth.signOut(); // Keluarkan sesi sampai user klik link verifikasi
                                            showVerificationSentDialog(email);
                                        });
                            })
                            .addOnFailureListener(e -> {
                                setLoading(false);
                                Toast.makeText(this, "Profile save error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showVerificationSentDialog(String email) {
        new AlertDialog.Builder(this)
                .setTitle("Verify Your Email")
                .setMessage("Account created! We have sent a verification link to:\n\n" + email
                        + "\n\nPlease click the link in your inbox (or spam folder), then log in.")
                .setCancelable(false)
                .setPositiveButton("Go to Login", (dialog, which) -> finish())
                .show();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
