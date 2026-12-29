package com.um.earthguardianum.modules.m2_tracker;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.services.FirebaseService;
import com.um.earthguardianum.modules.m2_tracker.Co2Calculator.ActionType;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeDashboardFragment extends Fragment implements LogActionBottomSheet.Listener {

    private static final double WEEKLY_GOAL_KG = 5.0;
    private static final int RECENT_LIMIT = 5;
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private TextView tvGreeting, tvTotalPoints, tvTotalCo2, tvTodayPoints,
            tvWeeklyGoal, tvEmptyRecent;
    private LinearProgressIndicator progressWeekly;
    private LinearLayout layoutWeekBars, layoutRecent;

    private ListenerRegistration userDocListener;

    private static class Entry {
        ActionType type;
        double quantity, co2;
        int points;
        Date time;
    }

    public HomeDashboardFragment() {
        super(R.layout.fragment_home_dashboard);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        tvGreeting = v.findViewById(R.id.tvGreeting);
        tvTotalPoints = v.findViewById(R.id.tvTotalPoints);
        tvTotalCo2 = v.findViewById(R.id.tvTotalCo2);
        tvTodayPoints = v.findViewById(R.id.tvTodayPoints);
        tvWeeklyGoal = v.findViewById(R.id.tvWeeklyGoal);
        tvEmptyRecent = v.findViewById(R.id.tvEmptyRecent);
        progressWeekly = v.findViewById(R.id.progressWeekly);
        layoutWeekBars = v.findViewById(R.id.layoutWeekBars);
        layoutRecent = v.findViewById(R.id.layoutRecent);

        showGreeting();

        v.findViewById(R.id.btnLogMain).setOnClickListener(x -> openSheet(0));
        v.findViewById(R.id.tileTransport).setOnClickListener(x -> openSheet(ActionType.SHUTTLE.ordinal()));
        v.findViewById(R.id.tileEnergy).setOnClickListener(x -> openSheet(ActionType.POWER_SAVING.ordinal()));
        v.findViewById(R.id.tileWaste).setOnClickListener(x -> openSheet(ActionType.RECYCLING.ordinal()));

        v.findViewById(R.id.btnProfile).setOnClickListener(x -> {
            if (getActivity() instanceof com.um.earthguardianum.MainActivity) {
                ((com.um.earthguardianum.MainActivity) getActivity()).openProfileScreen();
            }
        });

        renderWeekBars(new double[7], -1);
        listenUserStats();
        loadLogs();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) loadLogs();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (userDocListener != null) {
            userDocListener.remove();
            userDocListener = null;
        }
    }

    @Override
    public void onActionLogged() {
        loadLogs();
    }

    private void openSheet(int presetIndex) {
        LogActionBottomSheet.newInstance(presetIndex)
                .show(getChildFragmentManager(), "log_action");
    }

    private void showGreeting() {
        FirebaseUser user = FirebaseService.getInstance().getAuth().getCurrentUser();
        String name = "there";
        if (user != null) {
            if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
                name = user.getDisplayName();
            } else if (user.getEmail() != null) {
                name = user.getEmail().split("@")[0];
            }
        }
        tvGreeting.setText("Hi, " + name + " 👋");
    }

    // Real-time listener untuk total ecoPoints & CO2 dari dokumen users/{uid}
    private void listenUserStats() {
        FirebaseUser user = FirebaseService.getInstance().getAuth().getCurrentUser();
        if (user == null) return;

        if (userDocListener != null) {
            userDocListener.remove();
        }

        userDocListener = FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .addSnapshotListener((userDoc, e) -> {
                    if (!isAdded() || e != null || userDoc == null || !userDoc.exists()) return;
                    Long ecoPts = userDoc.getLong("ecoPoints");
                    Double totalCo2Doc = userDoc.getDouble("totalCo2Saved");
                    if (totalCo2Doc == null) totalCo2Doc = userDoc.getDouble("co2Saved");

                    if (ecoPts != null) {
                        tvTotalPoints.setText(String.valueOf(ecoPts));
                    }
                    if (totalCo2Doc != null) {
                        tvTotalCo2.setText(String.format(Locale.getDefault(), "%.2f kg CO₂ saved", totalCo2Doc));
                    }
                });
    }

    private void loadLogs() {
        FirebaseUser user = FirebaseService.getInstance().getAuth().getCurrentUser();
        if (user == null) return;

        FirebaseService.getInstance().getActivityLogsCollection()
                .whereEqualTo("uid", user.getUid())
                .get()
                .addOnSuccessListener(snap -> {
                    if (isAdded()) render(snap);
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Could not load activity: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void render(QuerySnapshot snap) {
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        long weekStart = cal.getTimeInMillis();
        int todayIndex = (int) ((todayStart - weekStart) / DAY_MS);

        int todayPoints = 0;
        double[] weekCo2 = new double[7];
        List<Entry> entries = new ArrayList<>();

        for (DocumentSnapshot doc : snap.getDocuments()) {
            Entry e = new Entry();
            try {
                e.type = ActionType.valueOf(String.valueOf(doc.getString("type")));
            } catch (IllegalArgumentException ex) {
                continue;
            }
            Double q = doc.getDouble("quantity");
            Double c = doc.getDouble("co2Saved");
            Long p = doc.getLong("points");
            Timestamp ts = doc.getTimestamp("timestamp");
            e.quantity = q != null ? q : 0;
            e.co2 = c != null ? c : 0;
            e.points = p != null ? p.intValue() : 0;
            e.time = ts != null ? ts.toDate() : new Date(0);
            entries.add(e);

            long t = e.time.getTime();
            if (t >= todayStart) todayPoints += e.points;
            if (t >= weekStart && t < weekStart + 7 * DAY_MS) {
                int idx = (int) ((t - weekStart) / DAY_MS);
                weekCo2[Math.min(6, idx)] += e.co2;
            }
        }

        double weekTotal = 0;
        for (double d : weekCo2) weekTotal += d;
        int pct = (int) Math.min(100, Math.round(weekTotal / WEEKLY_GOAL_KG * 100));

        tvTodayPoints.setText("+" + todayPoints + " today");
        tvWeeklyGoal.setText(String.format(Locale.getDefault(),
                "%.2f / %.1f kg CO₂ (%d%%)", weekTotal, WEEKLY_GOAL_KG, pct));
        progressWeekly.setProgressCompat(pct, true);

        renderWeekBars(weekCo2, todayIndex);
        renderRecent(entries);
    }

    private void renderWeekBars(double[] values, int todayIndex) {
        layoutWeekBars.removeAllViews();
        double max = 0.01;
        for (double d : values) max = Math.max(max, d);

        int minH = dp(6);
        int maxH = dp(88);

        for (int i = 0; i < 7; i++) {
            View bar = new View(requireContext());
            int h = minH + (int) ((values[i] / max) * (maxH - minH));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, h, 1f);
            lp.setMargins(dp(5), 0, dp(5), 0);
            bar.setLayoutParams(lp);

            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(dp(6));
            if (i == todayIndex) shape.setColor(0xFF2BB673);
            else if (values[i] > 0) shape.setColor(0xFF7FD6A8);
            else shape.setColor(0x33808080);
            bar.setBackground(shape);

            layoutWeekBars.addView(bar);
        }
    }

    private void renderRecent(List<Entry> entries) {
        layoutRecent.removeAllViews();
        if (entries.isEmpty()) {
            tvEmptyRecent.setVisibility(View.VISIBLE);
            return;
        }
        tvEmptyRecent.setVisibility(View.GONE);

        Collections.sort(entries, (a, b) -> b.time.compareTo(a.time));
        SimpleDateFormat fmt = new SimpleDateFormat("d MMM, HH:mm", Locale.getDefault());

        int count = Math.min(RECENT_LIMIT, entries.size());
        for (int i = 0; i < count; i++) {
            Entry e = entries.get(i);
            TextView row = new TextView(requireContext());
            row.setPadding(0, dp(8), 0, dp(8));
            row.setTextSize(14);
            row.setText(String.format(Locale.getDefault(),
                    "%s  %s · %.1f %s\n-%.2f kg CO₂ · +%d pts · %s",
                    e.type.emoji, e.type.label, e.quantity, e.type.unit,
                    e.co2, e.points, fmt.format(e.time)));
            layoutRecent.addView(row);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}