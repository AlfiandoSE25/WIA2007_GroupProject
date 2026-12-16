package com.um.earthguardianum.modules.m1_auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.User;
import com.um.earthguardianum.core.services.FirebaseService;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private TextView tvEmail, tvVerifiedBadge, tvTotalPoints, tvTotalCo2;
    private EditText etDisplayName;
    private Spinner spinnerFaculty, spinnerLiving;
    private MaterialButton btnSaveProfile, btnLogout;

    private FirebaseService firebaseService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        firebaseService = FirebaseService.getInstance();

        tvEmail = view.findViewById(R.id.tv_profile_email);
        tvVerifiedBadge = view.findViewById(R.id.tv_profile_verified_badge);
        tvTotalPoints = view.findViewById(R.id.tv_profile_total_points);
        tvTotalCo2 = view.findViewById(R.id.tv_profile_total_co2);
        etDisplayName = view.findViewById(R.id.et_profile_name);
        spinnerFaculty = view.findViewById(R.id.spinner_profile_faculty);
        spinnerLiving = view.findViewById(R.id.spinner_profile_living);
        btnSaveProfile = view.findViewById(R.id.btn_save_profile);
        btnLogout = view.findViewById(R.id.btn_logout);

        setupSpinners();
        loadUserProfile();

        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());
        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> facultyAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.um_faculties, android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(facultyAdapter);

        ArrayAdapter<CharSequence> livingAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.um_living_arrangements, android.R.layout.simple_spinner_dropdown_item);
        spinnerLiving.setAdapter(livingAdapter);
    }

    private void loadUserProfile() {
        FirebaseUser fbUser = firebaseService.getAuth().getCurrentUser();
        if (fbUser == null) return;

        tvEmail.setText(fbUser.getEmail());
        tvVerifiedBadge.setText(fbUser.isEmailVerified() ? "✅ Verified Account" : "⚠️ Unverified");

        firebaseService.getUserRef(fbUser.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    if (!isAdded()) return;
                    User user = snapshot.toObject(User.class);
                    if (user != null) {
                        etDisplayName.setText(user.getName());
                        tvTotalPoints.setText(String.format(Locale.US, "%d Pts", user.getEcoPoints()));
                        tvTotalCo2.setText(String.format(Locale.US, "%.2f kg CO₂", user.getTotalCo2Saved()));

                        selectSpinnerValue(spinnerFaculty, user.getFaculty());
                        selectSpinnerValue(spinnerLiving, user.getLivingStatus());
                    }
                });
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        if (value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveProfileChanges() {
        String uid = firebaseService.getCurrentUserId();
        if (uid == null) return;

        String newName = etDisplayName.getText().toString().trim();
        if (TextUtils.isEmpty(newName)) {
            etDisplayName.setError("Name cannot be empty");
            return;
        }

        String newFaculty = spinnerFaculty.getSelectedItem().toString();
        String newLiving = spinnerLiving.getSelectedItem().toString();

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Saving...");

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", newName);
        updates.put("faculty", newFaculty);
        updates.put("livingStatus", newLiving);

        firebaseService.getUserRef(uid).update(updates)
                .addOnSuccessListener(unused -> {
                    if (!isAdded()) return;
                    btnSaveProfile.setEnabled(true);
                    btnSaveProfile.setText("Save Changes");
                    Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    btnSaveProfile.setEnabled(true);
                    btnSaveProfile.setText("Save Changes");
                    Toast.makeText(requireContext(), "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void logoutUser() {
        firebaseService.getAuth().signOut();
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
