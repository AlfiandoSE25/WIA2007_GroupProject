package com.um.earthguardianum.modules.m2_tracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.services.FirebaseService;
import com.um.earthguardianum.modules.m2_tracker.Co2Calculator.ActionType;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LogActionBottomSheet extends BottomSheetDialogFragment {

    public interface Listener {
        /** Called after the action has been saved to Firestore. */
        void onActionLogged();
    }

    private static final String ARG_PRESET = "preset";

    /** presetIndex = ActionType ordinal to preselect, or 0 for the default. */
    public static LogActionBottomSheet newInstance(int presetIndex) {
        LogActionBottomSheet sheet = new LogActionBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_PRESET, presetIndex);
        sheet.setArguments(args);
        return sheet;
    }

    private Spinner spActionType;
    private EditText etQuantity;
    private ImageView ivProof;
    private TextView tvVerifyResult;
    private MaterialButton btnSubmit;

    private InputImage currentImage;
    private boolean verified = false;

    private final ImageLabeler labeler =
            ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

    private final ActivityResultLauncher<Void> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    ivProof.setImageBitmap(bitmap);
                    currentImage = InputImage.fromBitmap(bitmap, 0);
                    verify();
                }
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    ivProof.setImageURI(uri);
                    try {
                        currentImage = InputImage.fromFilePath(requireContext(), uri);
                        verify();
                    } catch (IOException e) {
                        tvVerifyResult.setText("Could not read that image.");
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_log_action, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        spActionType = v.findViewById(R.id.spActionType);
        etQuantity = v.findViewById(R.id.etQuantity);
        ivProof = v.findViewById(R.id.ivProof);
        tvVerifyResult = v.findViewById(R.id.tvVerifyResult);
        btnSubmit = v.findViewById(R.id.btnSubmit);

        ActionType[] types = ActionType.values();
        String[] labels = new String[types.length];
        for (int i = 0; i < types.length; i++) labels[i] = types[i].emoji + "  " + types[i].label;
        spActionType.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels));

        int preset = getArguments() != null ? getArguments().getInt(ARG_PRESET, 0) : 0;
        if (preset >= 0 && preset < types.length) spActionType.setSelection(preset);
        updateQuantityHint();

        // If the person changes the action type after adding a photo, re-check the same photo.
        spActionType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateQuantityHint();
                if (currentImage != null) verify();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        v.findViewById(R.id.btnCamera).setOnClickListener(b -> cameraLauncher.launch(null));
        v.findViewById(R.id.btnGallery).setOnClickListener(b -> galleryLauncher.launch("image/*"));
        btnSubmit.setOnClickListener(b -> submit());
    }

    private ActionType selectedType() {
        return ActionType.values()[spActionType.getSelectedItemPosition()];
    }

    private void updateQuantityHint() {
        etQuantity.setHint("Quantity (" + selectedType().unit + ")");
    }

    private void verify() {
        verified = false;
        btnSubmit.setEnabled(false);
        tvVerifyResult.setTextColor(tvVerifyResult.getTextColors().getDefaultColor());
        tvVerifyResult.setText("Checking photo...");

        final ActionType selected = selectedType();

        labeler.process(currentImage)
                .addOnSuccessListener(labels -> {
                    if (!isAdded()) return;
                    for (ImageLabel label : labels) {
                        if (Co2Calculator.labelMatches(selected, label.getText())) {
                            verified = true;
                            tvVerifyResult.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_primary));
                            tvVerifyResult.setText("Verified: looks like \"" + label.getText() + "\"");
                            btnSubmit.setEnabled(true);
                            return;
                        }
                    }
                    tvVerifyResult.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_error));
                    tvVerifyResult.setText("Photo doesn't match \"" + selected.label + "\". Try another photo.");
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    tvVerifyResult.setText("Verification failed: " + e.getMessage());
                });
    }

    private void submit() {
        if (!verified) return;

        double qty;
        try {
            qty = Double.parseDouble(etQuantity.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Enter a valid quantity", Toast.LENGTH_SHORT).show();
            return;
        }
        if (qty <= 0) {
            Toast.makeText(requireContext(), "Quantity must be above 0", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseService.getInstance().getAuth().getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Please log in first", Toast.LENGTH_SHORT).show();
            return;
        }

        ActionType type = selectedType();
        double co2Saved = Co2Calculator.carbonSaved(type, qty);
        int points = Co2Calculator.ecoPoints(type);

        Map<String, Object> log = new HashMap<>();
        log.put("uid", user.getUid());
        log.put("type", type.name());
        log.put("quantity", qty);
        log.put("co2Saved", co2Saved);
        log.put("points", points);
        log.put("verified", true);
        log.put("timestamp", Timestamp.now());

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Saving...");

        FirebaseService.getInstance().getActivityLogsCollection()
                .add(log)
                .addOnSuccessListener(ref -> {
                    // Increment ecoPoints & totalCo2Saved di users/{uid}
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("ecoPoints", FieldValue.increment(points));
                    updates.put("totalCo2Saved", FieldValue.increment(co2Saved));

                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(user.getUid())
                            .set(updates, SetOptions.merge())
                            .addOnSuccessListener(unused -> {
                                if (getParentFragment() instanceof Listener) {
                                    ((Listener) getParentFragment()).onActionLogged();
                                }
                                if (isAdded()) dismiss();
                            })
                            .addOnFailureListener(e -> {
                                if (!isAdded()) return;
                                btnSubmit.setEnabled(true);
                                btnSubmit.setText("Submit");
                                Toast.makeText(requireContext(), "Points update failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText("Submit");
                    Toast.makeText(requireContext(), "Save failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}