package com.um.earthguardianum.modules.m5_aicoach;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.um.earthguardianum.core.services.FirebaseService;
import com.um.earthguardianum.modules.m2_tracker.Co2Calculator.ActionType;

import java.util.List;
import java.util.Locale;

/** FR 5.1: builds the AI prompt from the user's campus profile and recent activity logs. */
public class RecommendationService {

    private static final long SEVEN_DAYS_MS = 7L * 24 * 60 * 60 * 1000;

    public interface Callback {
        void onReady(String prompt);
        void onError(String message);
    }

    public void buildPrompt(Callback callback) {
        FirebaseService firebase = FirebaseService.getInstance();
        String uid = firebase.getCurrentUserId();
        if (uid == null) {
            callback.onError("Please log in first");
            return;
        }
        firebase.getUserRef(uid).get()
                .addOnSuccessListener(user -> firebase.getActivityLogsCollection()
                        .whereEqualTo("uid", uid)
                        .get()
                        .addOnSuccessListener(logs -> callback.onReady(toPrompt(user, logs)))
                        .addOnFailureListener(e -> callback.onError("Could not load your activities")))
                .addOnFailureListener(e -> callback.onError("Could not load your profile"));
    }

    /** NFR 2: only faculty, living status and totals are sent. No name, email or user ID. */
    private String toPrompt(DocumentSnapshot user, QuerySnapshot logs) {
        ActionType[] types = ActionType.values();
        int[] counts = new int[types.length];
        double[] co2 = new double[types.length];
        long since = System.currentTimeMillis() - SEVEN_DAYS_MS;

        List<DocumentSnapshot> documents = logs.getDocuments();
        for (DocumentSnapshot log : documents) {
            Timestamp time = log.getTimestamp("timestamp");
            if (time == null || time.toDate().getTime() < since) continue;
            for (ActionType type : types) {
                if (type.name().equals(log.getString("type"))) {
                    Double saved = log.getDouble("co2Saved");
                    counts[type.ordinal()]++;
                    co2[type.ordinal()] += saved == null ? 0 : saved;
                }
            }
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("Give me 3 personalised, actionable tips to reduce my daily carbon emissions at UM. ")
                .append("Focus on the categories I do least.\n")
                .append("Faculty: ").append(valueOf(user, "faculty")).append('\n')
                .append("Living arrangement: ").append(valueOf(user, "livingStatus")).append('\n')
                .append("My activities in the last 7 days:\n");
        for (ActionType type : types) {
            prompt.append(String.format(Locale.US, "- %s: %d times, %.2f kg CO2 saved\n",
                    type.label, counts[type.ordinal()], co2[type.ordinal()]));
        }
        return prompt.toString();
    }

    private static String valueOf(DocumentSnapshot document, String field) {
        String value = document.getString(field);
        return value == null || value.isEmpty() ? "unknown" : value;
    }
}
