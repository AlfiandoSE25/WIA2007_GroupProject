package com.um.earthguardianum.modules.m5_aicoach;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.um.earthguardianum.core.services.FirebaseService;
import com.um.earthguardianum.modules.m2_tracker.Co2Calculator.ActionType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** FR 5.3: anonymised activity and CO2 totals per faculty. */
public class FacultyAnalyticsService {

    /** Smaller groups are hidden so one student cannot be identified from the totals. */
    private static final int MIN_STUDENTS = 3;

    public interface Callback {
        void onReady(String report);
        void onError(String message);
    }

    private static class Totals {
        final Set<String> students = new HashSet<>();
        int actions;
        double co2;
        final int[] byType = new int[ActionType.values().length];
    }

    public void loadReport(Callback callback) {
        FirebaseService firebase = FirebaseService.getInstance();
        firebase.getUsersCollection().get()
                .addOnSuccessListener(users -> firebase.getActivityLogsCollection().get()
                        .addOnSuccessListener(logs -> callback.onReady(toReport(users, logs)))
                        .addOnFailureListener(e -> callback.onError("Could not load activities: " + e.getMessage())))
                .addOnFailureListener(e -> callback.onError("Could not load faculties: " + e.getMessage()));
    }

    private String toReport(QuerySnapshot users, QuerySnapshot logs) {
        Map<String, String> facultyByUid = new HashMap<>();
        for (DocumentSnapshot user : users) {
            String faculty = user.getString("faculty");
            if (faculty != null && !faculty.isEmpty()) facultyByUid.put(user.getId(), faculty);
        }

        // User IDs are only used here to count students. They never appear in the report.
        Map<String, Totals> byFaculty = new TreeMap<>();
        for (DocumentSnapshot log : logs) {
            String uid = log.getString("uid");
            String faculty = facultyByUid.get(uid);
            if (faculty == null) continue;
            Totals totals = byFaculty.get(faculty);
            if (totals == null) {
                totals = new Totals();
                byFaculty.put(faculty, totals);
            }
            Double co2 = log.getDouble("co2Saved");
            totals.students.add(uid);
            totals.actions++;
            totals.co2 += co2 == null ? 0 : co2;
            for (ActionType type : ActionType.values()) {
                if (type.name().equals(log.getString("type"))) totals.byType[type.ordinal()]++;
            }
        }

        StringBuilder report = new StringBuilder("Faculty sustainability summary (all time)\n");
        int hidden = 0;
        for (Map.Entry<String, Totals> entry : byFaculty.entrySet()) {
            Totals t = entry.getValue();
            if (t.students.size() < MIN_STUDENTS) {
                hidden++;
                continue;
            }
            report.append(String.format(Locale.US, "\n%s\n%d students, %d actions, %.2f kg CO2 saved\n",
                    entry.getKey(), t.students.size(), t.actions, t.co2));
            report.append(insight(t.byType));
        }
        if (hidden > 0) {
            report.append("\nHidden for privacy: ").append(hidden)
                    .append(" faculty group(s) with fewer than ").append(MIN_STUDENTS).append(" students.");
        }
        if (byFaculty.isEmpty()) report.append("\nNo activity data yet.");
        return report.toString();
    }

    /** Planning insight: which action is logged most and least in this faculty. */
    private static String insight(int[] counts) {
        ActionType[] types = ActionType.values();
        int most = 0;
        int least = 0;
        for (int i = 1; i < counts.length; i++) {
            if (counts[i] > counts[most]) most = i;
            if (counts[i] < counts[least]) least = i;
        }
        if (counts[most] == 0) return "Insight: no tracker actions yet.\n";
        if (counts[most] == counts[least]) return "Insight: all categories are logged equally.\n";
        return "Most logged: " + types[most].label + "\n"
                + "Needs attention: " + types[least].label + " (" + counts[least] + " logs)\n";
    }
}
