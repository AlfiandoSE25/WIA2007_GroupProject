package com.um.earthguardianum.core.repository;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.Badge;
import com.um.earthguardianum.core.models.Challenge;
import com.um.earthguardianum.core.models.ClimateCard;
import com.um.earthguardianum.core.models.FacultyScore;
import com.um.earthguardianum.core.models.QuizQuestion;
import com.um.earthguardianum.core.models.User;
import com.um.earthguardianum.core.services.FirebaseService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class PointsManager {

    private static PointsManager instance;

    // Local Mock Data Stores
    private final Map<String, FacultyScore> facultyScoreMap = new HashMap<>();
    private final List<User> mockUsersList = new ArrayList<>();
    private final List<Challenge> mockChallengesList = new ArrayList<>();
    private final List<Badge> badgeMasterList = new ArrayList<>();
    private final List<ClimateCard> climateCardsList = new ArrayList<>();
    private final List<QuizQuestion> questionBankList = new ArrayList<>();

    public interface OnPointsUpdatedCallback {
        void onSuccess(int updatedUserPoints, int updatedFacultyPoints);
        void onError(String errorMessage);
    }

    private PointsManager() {
        initializeMockData();
    }

    public static synchronized PointsManager getInstance() {
        if (instance == null) {
            instance = new PointsManager();
        }
        return instance;
    }

    private void initializeMockData() {
        // 1. Initial UM Faculties
        String[] faculties = new String[]{
                "Faculty of Computer Science & Information Technology (FSKTM)",
                "Faculty of Engineering (FK)",
                "Faculty of Science (FS)",
                "Faculty of Business & Economics (FPE)",
                "Faculty of Medicine (FOM)",
                "Faculty of Law (FUU)",
                "Faculty of Arts & Social Sciences (FSSS)",
                "Faculty of Education (FP)",
                "Faculty of Languages & Linguistics (FBL)",
                "Faculty of Built Environment (FAB)",
                "Faculty of Dentistry (FOD)",
                "Faculty of Pharmacy (FOP)",
                "Faculty of Creative Arts (FSK)",
                "Academy of Islamic Studies (APIUM)",
                "Academy of Malay Studies (APM)"
        };

        for (String fName : faculties) {
            String abbr = extractAbbreviation(fName);
            facultyScoreMap.put(fName, new FacultyScore(fName, abbr, 0, 0.0, 0, 0));
        }

        // Mock Faculty base points for realistic competition
        updateFacultyBasePoints("Faculty of Computer Science & Information Technology (FSKTM)", 1250, 45.2, 14);
        updateFacultyBasePoints("Faculty of Engineering (FK)", 1180, 41.0, 18);
        updateFacultyBasePoints("Faculty of Science (FS)", 940, 32.5, 12);
        updateFacultyBasePoints("Faculty of Business & Economics (FPE)", 820, 28.0, 10);
        updateFacultyBasePoints("Faculty of Medicine (FOM)", 760, 24.5, 9);
        updateFacultyBasePoints("Faculty of Law (FUU)", 610, 19.0, 7);

        // 2. Badges Master Definitions
        badgeMasterList.add(new Badge("ECO_STARTER", "Eco-Starter",
                "Logged your first low-carbon action or earned your first Eco-Points.",
                "Earn > 0 Eco-Points", 1, R.drawable.badge_eco_starter, false));

        badgeMasterList.add(new Badge("SHUTTLE_HERO", "Shuttle Hero",
                "Commuted via UM Shuttle Bus 3+ times to cut transit emissions.",
                "Log 3 Shuttle Bus trips", 3, R.drawable.badge_shuttle_hero, false));

        badgeMasterList.add(new Badge("POWER_SAVER", "Power Saver",
                "Practiced energy conservation in UM study spaces 3+ times.",
                "Log 3 Power Saving actions", 3, R.drawable.badge_power_saver, false));

        badgeMasterList.add(new Badge("WASTE_WARRIOR", "Waste Warrior",
                "Recycled waste or reduced single-use items on campus 3+ times.",
                "Log 3 Recycling actions", 3, R.drawable.badge_waste_warrior, false));

        badgeMasterList.add(new Badge("QUIZ_MASTER", "Quiz Master",
                "Completed daily eco-quizzes testing climate awareness.",
                "Complete 1 Daily Quiz", 1, R.drawable.badge_eco_starter, false));

        badgeMasterList.add(new Badge("EARTH_GUARDIAN", "Earth Guardian",
                "Reached 200+ total Eco-Points for UM campus sustainability.",
                "Reach 200 Total Eco-Points", 200, R.drawable.badge_shuttle_hero, false));

        // 3. Daily & Weekly Campus Challenges
        long oneWeekMs = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000);
        mockChallengesList.add(new Challenge("CHALLENGE_QUIZ", "Daily Climate Scholar",
                "Complete today's Daily Eco-Quiz on campus sustainability", "daily", 1, 0,
                oneWeekMs, 20, "📝"));

        mockChallengesList.add(new Challenge("CHALLENGE_SHUTTLE", "Weekly Shuttle Commuter",
                "Commute via UM Shuttle Bus 3 times this week", "weekly", 3, 0,
                oneWeekMs, 50, "🚌"));

        mockChallengesList.add(new Challenge("CHALLENGE_POWER", "Campus Energy Saver",
                "Log 2 power-saving actions in UM faculties or residential colleges", "weekly", 2, 0,
                oneWeekMs, 40, "⚡"));

        mockChallengesList.add(new Challenge("CHALLENGE_WASTE", "Zero Waste Warrior",
                "Recycle campus waste or use reusable containers 2 times", "weekly", 2, 0,
                oneWeekMs, 40, "♻️"));

        // 4. Climate Cards (Bite-Sized Education)
        climateCardsList.add(new ClimateCard(1, "SDG 13: CLIMATE ACTION",
                "Targeting Net-Zero at Universiti Malaya",
                "Campus Sustainability Initiative",
                "Universiti Malaya is actively committing to reducing campus carbon emissions through solar energy adoption, LED lighting, and low-carbon commuting options.",
                "💡 Tip: Join campus green events & track habits on EarthGuardian UM!", "🌍"));

        climateCardsList.add(new ClimateCard(2, "CAMPUS MOBILITY",
                "UM Shuttle Bus vs Personal Driving",
                "Lowering Campus Transit Emissions",
                "Over 60% of UM campus transit emissions originate from private student & staff vehicles commuting daily around Pantai Valley.",
                "💡 Tip: Riding the UM shuttle bus saves ~0.85 kg CO₂ per trip compared to driving!", "🚌"));

        climateCardsList.add(new ClimateCard(3, "ENERGY EFFICIENCY",
                "Power Down Lecture & Study Halls",
                "Small Actions, Big Impact",
                "Unplugging devices, switching off lights, and keeping AC at 24°C in faculty rooms reduces campus peak power usage by up to 12%.",
                "💡 Tip: Turn off air conditioners & lights when leaving study rooms or library pods.", "⚡"));

        climateCardsList.add(new ClimateCard(4, "WASTE REDUCTION",
                "Sort Smart at UM Recycling Bins",
                "Circular Economy on Campus",
                "UM campus collection points accept plastics, paper, and aluminum. Properly sorting waste prevents tons of recyclables from entering landfills.",
                "💡 Tip: Bring reusable tumblers to UM cafeterias to cut single-use plastic waste!", "♻️"));

        climateCardsList.add(new ClimateCard(5, "FOOD SUSTAINABILITY",
                "Mindful Meals at Campus Cafeterias",
                "Preventing Landfill Methane",
                "Food waste decomposing in landfills generates methane, a greenhouse gas 28x more damaging than CO₂ over a 100-year period.",
                "💡 Tip: Order portions you can finish & support UM organic composting initiatives!", "🥗"));

        // 5. Quiz Questions Bank
        questionBankList.add(new QuizQuestion(1,
                "What is the primary benefit of commuting via UM shuttle bus instead of driving a personal car?",
                Arrays.asList(
                        "A. Saves parking fees only",
                        "B. Reduces single-occupancy vehicular carbon emissions",
                        "C. Increases bus speeds",
                        "D. Promotes vehicle sales"
                ), 1,
                "Riding the UM shuttle bus cuts single-occupancy trips, saving ~0.85 kg CO₂ per trip!",
                "Campus Mobility"));

        questionBankList.add(new QuizQuestion(2,
                "According to SDG 13 (Climate Action), what is a key target for educational institutions like Universiti Malaya?",
                Arrays.asList(
                        "A. Increase paper consumption in exams",
                        "B. Build fossil-fuel power generators on campus",
                        "C. Integrate climate change measures into institutional policies & student awareness",
                        "D. Ban public transit access"
                ), 2,
                "Target 13.3 aims to improve education, awareness, and human capacity on climate change mitigation.",
                "SDG 13 Action"));

        questionBankList.add(new QuizQuestion(3,
                "Leaving air conditioning running in an empty UM tutorial room for 2 hours wastes roughly how much energy?",
                Arrays.asList(
                        "A. 0.1 kWh",
                        "B. 3.0 to 5.0 kWh",
                        "C. 50.0 kWh",
                        "D. 100.0 kWh"
                ), 1,
                "Standard campus AC units consume ~1.5 to 2.5 kW/hr. Turning them off when leaving saves significant energy!",
                "Energy Efficiency"));

        questionBankList.add(new QuizQuestion(4,
                "Which type of campus waste takes the longest time (up to 450+ years) to decompose in landfills if not recycled?",
                Arrays.asList(
                        "A. Single-use plastic bottles & straws",
                        "B. Banana peels & fruit scraps",
                        "C. Paper notebooks",
                        "D. Wooden pencils"
                ), 0,
                "Plastics take hundreds of years to decompose. UM Zero Waste initiative encourages recycling plastics at campus bins.",
                "Waste Management"));

        questionBankList.add(new QuizQuestion(5,
                "What does the 'Net-Zero Carbon Campus' target aim to achieve for Universiti Malaya?",
                Arrays.asList(
                        "A. Zero electricity usage across campus",
                        "B. Balancing emitted greenhouse gases with equivalent campus carbon removal & sustainability",
                        "C. Closing all academic faculties",
                        "D. Stopping all research activities"
                ), 1,
                "Net-zero means balancing greenhouse gas emissions with carbon reduction initiatives and renewable energy on campus!",
                "SDG 13 Action"));
    }

    private void updateFacultyBasePoints(String fName, int pts, double co2, int students) {
        FacultyScore fs = facultyScoreMap.get(fName);
        if (fs != null) {
            fs.setTotalEcoPoints(pts);
            fs.setTotalCo2Saved(co2);
            fs.setStudentCount(students);
        }
    }

    /**
     * Adds Eco-Points to both the user and their affiliated UM Faculty.
     */
    public void addEcoPoints(User user, int points, double co2Saved, String sourceAction, OnPointsUpdatedCallback callback) {
        if (user == null) {
            if (callback != null) callback.onError("User cannot be null");
            return;
        }

        // 1. Update User local score
        user.setEcoPoints(user.getEcoPoints() + points);
        user.setTotalCo2Saved(user.getTotalCo2Saved() + co2Saved);

        // 2. Update Faculty aggregate score
        String facName = user.getFaculty();
        FacultyScore facultyScore = null;
        if (facName != null && !facName.isEmpty()) {
            facultyScore = facultyScoreMap.get(facName);
            if (facultyScore == null) {
                facultyScore = new FacultyScore(facName, extractAbbreviation(facName), 0, 0.0, 1, 0);
                facultyScoreMap.put(facName, facultyScore);
            }
            facultyScore.setTotalEcoPoints(facultyScore.getTotalEcoPoints() + points);
            facultyScore.setTotalCo2Saved(facultyScore.getTotalCo2Saved() + co2Saved);
        }

        // 3. Update Challenge progress
        updateChallengeProgress(sourceAction, 1);

        // 4. Evaluate Badge Unlocks
        evaluateBadges(user, sourceAction);

        int updatedUserPoints = user.getEcoPoints();
        int updatedFacultyPoints = facultyScore != null ? facultyScore.getTotalEcoPoints() : updatedUserPoints;

        // 5. Sync to Firestore if user is authenticated
        FirebaseUser fbUser = FirebaseService.getInstance().getAuth().getCurrentUser();
        if (fbUser != null) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("ecoPoints", user.getEcoPoints());
            updates.put("totalCo2Saved", user.getTotalCo2Saved());
            updates.put("unlockedBadges", user.getUnlockedBadges());
            if (user.getLastQuizDate() != null) {
                updates.put("lastQuizDate", user.getLastQuizDate());
            }

            FirebaseService.getInstance().getUserRef(fbUser.getUid())
                    .update(updates)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            // Also log activity doc
                            Map<String, Object> log = new HashMap<>();
                            log.put("uid", fbUser.getUid());
                            log.put("type", sourceAction != null ? sourceAction : "ECO_ACTION");
                            log.put("quantity", 1.0);
                            log.put("co2Saved", co2Saved);
                            log.put("points", points);
                            log.put("verified", true);
                            log.put("timestamp", Timestamp.now());
                            FirebaseService.getInstance().getActivityLogsCollection().add(log);

                            if (callback != null) callback.onSuccess(updatedUserPoints, updatedFacultyPoints);
                        } else {
                            if (callback != null) callback.onSuccess(updatedUserPoints, updatedFacultyPoints);
                        }
                    });
        } else {
            if (callback != null) callback.onSuccess(updatedUserPoints, updatedFacultyPoints);
        }
    }

    private void updateChallengeProgress(String actionType, int increment) {
        if (actionType == null) return;
        for (Challenge c : mockChallengesList) {
            if ("QUIZ".equalsIgnoreCase(actionType) && "CHALLENGE_QUIZ".equals(c.getId())) {
                c.setCurrentProgress(Math.min(c.getTargetCount(), c.getCurrentProgress() + increment));
            } else if ("SHUTTLE".equalsIgnoreCase(actionType) && "CHALLENGE_SHUTTLE".equals(c.getId())) {
                c.setCurrentProgress(Math.min(c.getTargetCount(), c.getCurrentProgress() + increment));
            } else if ("POWER_SAVING".equalsIgnoreCase(actionType) && "CHALLENGE_POWER".equals(c.getId())) {
                c.setCurrentProgress(Math.min(c.getTargetCount(), c.getCurrentProgress() + increment));
            } else if ("RECYCLING".equalsIgnoreCase(actionType) && "CHALLENGE_WASTE".equals(c.getId())) {
                c.setCurrentProgress(Math.min(c.getTargetCount(), c.getCurrentProgress() + increment));
            }
        }
    }

    private void evaluateBadges(User user, String sourceAction) {
        if (user == null) return;
        List<String> unlocked = user.getUnlockedBadges();
        Set<String> set = new HashSet<>(unlocked);

        if (user.getEcoPoints() > 0 && !set.contains("ECO_STARTER")) {
            set.add("ECO_STARTER");
        }
        if ("QUIZ".equalsIgnoreCase(sourceAction) && !set.contains("QUIZ_MASTER")) {
            set.add("QUIZ_MASTER");
        }
        if (user.getEcoPoints() >= 200 && !set.contains("EARTH_GUARDIAN")) {
            set.add("EARTH_GUARDIAN");
        }

        user.setUnlockedBadges(new ArrayList<>(set));
    }

    public List<FacultyScore> getFacultyLeaderboard() {
        List<FacultyScore> list = new ArrayList<>(facultyScoreMap.values());
        Collections.sort(list, (a, b) -> Integer.compare(b.getTotalEcoPoints(), a.getTotalEcoPoints()));
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(i + 1);
        }
        return list;
    }

    public List<Badge> getBadgesForUser(User user) {
        Set<String> unlockedSet = new HashSet<>(user != null ? user.getUnlockedBadges() : new ArrayList<>());
        List<Badge> result = new ArrayList<>();
        for (Badge b : badgeMasterList) {
            boolean unlocked = unlockedSet.contains(b.getId());
            result.add(new Badge(b.getId(), b.getName(), b.getDescription(), b.getCriteria(),
                    b.getMilestoneThreshold(), b.getIconResId(), unlocked));
        }
        return result;
    }

    public List<Challenge> getChallenges() {
        return mockChallengesList;
    }

    public List<ClimateCard> getClimateCards() {
        return climateCardsList;
    }

    public List<QuizQuestion> getDailyQuizQuestions(String dateKey) {
        int seed = dateKey != null ? dateKey.hashCode() : 42;
        List<QuizQuestion> shuffled = new ArrayList<>(questionBankList);
        Collections.shuffle(shuffled, new Random(seed));
        return new ArrayList<>(shuffled.subList(0, Math.min(3, shuffled.size())));
    }

    private String extractAbbreviation(String facultyFullName) {
        if (facultyFullName == null || facultyFullName.isEmpty()) return "UM";
        int startParen = facultyFullName.indexOf('(');
        int endParen = facultyFullName.indexOf(')');
        if (startParen != -1 && endParen > startParen) {
            return facultyFullName.substring(startParen + 1, endParen);
        }
        return "UM";
    }
}