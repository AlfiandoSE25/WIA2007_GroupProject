package com.um.earthguardianum.modules.m3_gamification;

import com.google.firebase.firestore.DocumentSnapshot;
import com.um.earthguardianum.core.models.Badge;
import com.um.earthguardianum.core.models.Challenge;
import com.um.earthguardianum.core.models.User;
import com.um.earthguardianum.core.repository.DataRepository;
import com.um.earthguardianum.core.services.FirebaseService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChallengeBadgeManager {

    public interface OnBadgesEvaluatedListener {
        void onBadgesEvaluated(List<String> newlyUnlocked, List<String> currentUnlocked);
    }

    public static List<Badge> getAllBadges(User user) {
        return DataRepository.getInstance().getBadgesForUser(user);
    }

    public static List<Challenge> getCampusChallenges() {
        return DataRepository.getInstance().getChallenges();
    }

    public static void checkAndUnlockBadges(User user, List<DocumentSnapshot> logDocs, OnBadgesEvaluatedListener listener) {
        if (user == null || user.getUid() == null) return;

        List<String> currentUnlocked = new ArrayList<>(user.getUnlockedBadges());
        Set<String> unlockedSet = new HashSet<>(currentUnlocked);
        List<String> newlyUnlocked = new ArrayList<>();

        int points = user.getEcoPoints();
        int shuttleCount = 0;
        int powerCount = 0;
        int wasteCount = 0;
        int quizCount = 0;

        if (logDocs != null) {
            for (DocumentSnapshot doc : logDocs) {
                String type = doc.getString("type");
                if (type == null) continue;
                switch (type) {
                    case "SHUTTLE": shuttleCount++; break;
                    case "POWER_SAVING": powerCount++; break;
                    case "RECYCLING": wasteCount++; break;
                    case "QUIZ": quizCount++; break;
                }
            }
        }

        if (user.getLastQuizDate() != null && !user.getLastQuizDate().isEmpty() && quizCount == 0) {
            quizCount = 1;
        }

        if ((points > 0 || (logDocs != null && !logDocs.isEmpty())) && !unlockedSet.contains("ECO_STARTER")) {
            newlyUnlocked.add("ECO_STARTER");
            unlockedSet.add("ECO_STARTER");
        }

        if (shuttleCount >= 3 && !unlockedSet.contains("SHUTTLE_HERO")) {
            newlyUnlocked.add("SHUTTLE_HERO");
            unlockedSet.add("SHUTTLE_HERO");
        }

        if (powerCount >= 3 && !unlockedSet.contains("POWER_SAVER")) {
            newlyUnlocked.add("POWER_SAVER");
            unlockedSet.add("POWER_SAVER");
        }

        if (wasteCount >= 3 && !unlockedSet.contains("WASTE_WARRIOR")) {
            newlyUnlocked.add("WASTE_WARRIOR");
            unlockedSet.add("WASTE_WARRIOR");
        }

        if (quizCount >= 1 && !unlockedSet.contains("QUIZ_MASTER")) {
            newlyUnlocked.add("QUIZ_MASTER");
            unlockedSet.add("QUIZ_MASTER");
        }

        if (points >= 200 && !unlockedSet.contains("EARTH_GUARDIAN")) {
            newlyUnlocked.add("EARTH_GUARDIAN");
            unlockedSet.add("EARTH_GUARDIAN");
        }

        List<String> updatedList = new ArrayList<>(unlockedSet);
        user.setUnlockedBadges(updatedList);

        if (!newlyUnlocked.isEmpty() && !"local_guest".equals(user.getUid())) {
            FirebaseService.getInstance().getUserRef(user.getUid())
                    .update("unlockedBadges", updatedList)
                    .addOnCompleteListener(task -> {
                        if (listener != null) {
                            listener.onBadgesEvaluated(newlyUnlocked, updatedList);
                        }
                    });
        } else {
            if (listener != null) {
                listener.onBadgesEvaluated(newlyUnlocked, updatedList);
            }
        }
    }
}