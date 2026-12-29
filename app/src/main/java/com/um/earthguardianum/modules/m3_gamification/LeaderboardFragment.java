package com.um.earthguardianum.modules.m3_gamification;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.Badge;
import com.um.earthguardianum.core.models.Challenge;
import com.um.earthguardianum.core.models.FacultyScore;
import com.um.earthguardianum.core.models.User;
import com.um.earthguardianum.core.repository.DataRepository;
import com.um.earthguardianum.core.repository.PointsManager;
import com.um.earthguardianum.core.services.FirebaseService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class LeaderboardFragment extends Fragment {

    private TextView tvUserFacultyRankTitle, tvUserRankSummary;
    private MaterialButton btnTabFaculties, btnTabStudents, btnTabBadges;
    private ProgressBar progressBar;
    private RecyclerView rvFacultyLeaderboard, rvStudentLeaderboard, rvBadges, rvChallenges;
    private NestedScrollView scrollBadgesChallenges;

    private FacultyRankAdapter facultyAdapter;
    private StudentRankAdapter studentAdapter;
    private BadgesAdapter badgesAdapter;
    private ChallengesAdapter challengesAdapter;

    private FirebaseService firebaseService;
    private DataRepository dataRepository;
    private User currentUser;
    private List<DocumentSnapshot> currentUserLogs = new ArrayList<>();
    private ListenerRegistration realTimeListener;

    public LeaderboardFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_leaderboard, container, false);

        firebaseService = FirebaseService.getInstance();
        dataRepository = DataRepository.getInstance();

        tvUserFacultyRankTitle = view.findViewById(R.id.tv_user_faculty_rank_title);
        tvUserRankSummary = view.findViewById(R.id.tv_user_rank_summary);
        btnTabFaculties = view.findViewById(R.id.btn_tab_faculties);
        btnTabStudents = view.findViewById(R.id.btn_tab_students);
        btnTabBadges = view.findViewById(R.id.btn_tab_badges);
        progressBar = view.findViewById(R.id.progress_leaderboard);

        rvFacultyLeaderboard = view.findViewById(R.id.rv_faculty_leaderboard);
        rvStudentLeaderboard = view.findViewById(R.id.rv_student_leaderboard);
        rvBadges = view.findViewById(R.id.rv_badges);
        rvChallenges = view.findViewById(R.id.rv_challenges);
        scrollBadgesChallenges = view.findViewById(R.id.scroll_badges_challenges);

        MaterialButton btnRefresh = view.findViewById(R.id.btn_refresh_leaderboard);
        btnRefresh.setOnClickListener(v -> loadLeaderboardData());

        setupRecyclerViews();
        setupTabs();

        loadLeaderboardData();
        setupRealTimeListener();

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (realTimeListener != null) {
            realTimeListener.remove();
            realTimeListener = null;
        }
    }

    private void setupRecyclerViews() {
        facultyAdapter = new FacultyRankAdapter();
        rvFacultyLeaderboard.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFacultyLeaderboard.setAdapter(facultyAdapter);

        studentAdapter = new StudentRankAdapter();
        rvStudentLeaderboard.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvStudentLeaderboard.setAdapter(studentAdapter);

        // Grid Layout with 3 Columns for FR 3.2 Badges
        badgesAdapter = new BadgesAdapter();
        rvBadges.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        rvBadges.setAdapter(badgesAdapter);

        // RecyclerView with ChallengesAdapter for FR 3.1 Campus Challenges
        challengesAdapter = new ChallengesAdapter();
        rvChallenges.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvChallenges.setAdapter(challengesAdapter);

        challengesAdapter.setActionListener(challenge -> incrementChallengeProgress(challenge.getId()));
    }

    private void setupTabs() {
        btnTabFaculties.setOnClickListener(v -> selectTab(0));
        btnTabStudents.setOnClickListener(v -> selectTab(1));
        btnTabBadges.setOnClickListener(v -> selectTab(2));
        selectTab(0);
    }

    private void selectTab(int index) {
        rvFacultyLeaderboard.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        rvStudentLeaderboard.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        scrollBadgesChallenges.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        updateTabButtonStyle(btnTabFaculties, index == 0);
        updateTabButtonStyle(btnTabStudents, index == 1);
        updateTabButtonStyle(btnTabBadges, index == 2);
    }

    private void updateTabButtonStyle(MaterialButton button, boolean selected) {
        if (selected) {
            button.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_header)));
            button.setTextColor(Color.WHITE);
            button.setStrokeWidth(0);
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_card_bg)));
            button.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_text_dark));
            button.setStrokeColor(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_outline)));
            button.setStrokeWidth(2);
        }
    }

    private void setupRealTimeListener() {
        // FR 3.3: Firestore SnapshotListener for real-time live updates
        realTimeListener = firebaseService.getUsersCollection()
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null || !isAdded()) return;
                    FirebaseUser fbUser = firebaseService.getAuth().getCurrentUser();
                    String currentUid = fbUser != null ? fbUser.getUid() : "local_guest";
                    processUserSnapshot(snapshot, currentUid);
                });
    }

    private void loadLeaderboardData() {
        progressBar.setVisibility(View.VISIBLE);

        FirebaseUser fbUser = firebaseService.getAuth().getCurrentUser();
        String currentUid = fbUser != null ? fbUser.getUid() : "local_guest";

        firebaseService.getUsersCollection().get()
                .addOnSuccessListener(userSnap -> {
                    if (!isAdded()) return;
                    progressBar.setVisibility(View.GONE);
                    processUserSnapshot(userSnap, currentUid);
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    progressBar.setVisibility(View.GONE);
                    if (currentUser == null) {
                        currentUser = new User("guest", "UM Student", "student@um.edu.my",
                                "Faculty of Computer Science & Information Technology (FSKTM)", "On-Campus", 150, 6.5);
                    }
                    renderLeaderboardData(Collections.singletonList(currentUser));
                });

        if (fbUser != null) {
            firebaseService.getActivityLogsCollection()
                    .whereEqualTo("uid", currentUid)
                    .get()
                    .addOnSuccessListener(logSnap -> {
                        if (!isAdded()) return;
                        currentUserLogs = logSnap.getDocuments();
                        if (currentUser != null) {
                            evaluateBadgesAndChallenges();
                        }
                    });
        }
    }

    private void processUserSnapshot(QuerySnapshot snapshot, String currentUid) {
        List<User> userList = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            User user = doc.toObject(User.class);
            if (user != null) {
                userList.add(user);
                if (currentUid.equals(user.getUid())) {
                    currentUser = user;
                }
            }
        }

        if (currentUser == null) {
            currentUser = new User(currentUid, "UM Student", "student@um.edu.my",
                    "Faculty of Computer Science & Information Technology (FSKTM)", "On-Campus", 150, 6.5);
            userList.add(currentUser);
        }

        renderLeaderboardData(userList);
    }

    private void renderLeaderboardData(List<User> users) {
        List<FacultyScore> facultyScores = dataRepository.getFacultyLeaderboard();
        String userFacultyName = currentUser != null ? currentUser.getFaculty() : "";

        facultyAdapter.setFacultyList(facultyScores, userFacultyName);

        Collections.sort(users, (a, b) -> Integer.compare(b.getEcoPoints(), a.getEcoPoints()));
        List<StudentRankAdapter.StudentRankItem> studentRankItems = new ArrayList<>();
        int userPersonalRank = -1;

        String currentUid = currentUser != null ? currentUser.getUid() : "";
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            int rankNum = i + 1;
            boolean isSelf = (currentUid != null && currentUid.equals(u.getUid()));
            if (isSelf) userPersonalRank = rankNum;

            studentRankItems.add(new StudentRankAdapter.StudentRankItem(rankNum, u, isSelf));
        }
        studentAdapter.setStudentList(studentRankItems);

        if (currentUser != null) {
            String facAbbr = extractAbbreviation(currentUser.getFaculty());
            tvUserFacultyRankTitle.setText("Your Faculty: " + facAbbr);
            tvUserRankSummary.setText(String.format(Locale.US,
                    "Personal Score: %d Pts · Rank: #%s",
                    currentUser.getEcoPoints(),
                    userPersonalRank > 0 ? String.valueOf(userPersonalRank) : "-"));

            evaluateBadgesAndChallenges();
        }
    }

    public void incrementChallengeProgress(String challengeId) {
        if (challengeId == null) return;

        List<Challenge> challenges = dataRepository.getChallenges();
        for (Challenge challenge : challenges) {
            if (challengeId.equals(challenge.getId())) {
                if (challenge.isCompleted()) {
                    Toast.makeText(requireContext(), "Challenge already completed!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int newProgress = challenge.getCurrentProgress() + 1;
                challenge.setCurrentProgress(newProgress);

                boolean justCompleted = (newProgress >= challenge.getTargetCount());

                if (justCompleted && currentUser != null) {
                    // Award challenge points
                    final int reward = challenge.getRewardPoints();
                    dataRepository.addEcoPoints(currentUser, reward, 0.50, challengeId, new PointsManager.OnPointsUpdatedCallback() {
                        @Override
                        public void onSuccess(int updatedUserPoints, int updatedFacultyPoints) {
                            if (!isAdded()) return;
                            showSnackbar("🎉 Challenge Completed: " + challenge.getTitle() + "! +" + reward + " Pts Earned!");
                            loadLeaderboardData();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (!isAdded()) return;
                            showSnackbar("🎉 Challenge Completed: " + challenge.getTitle() + "! +" + reward + " Pts!");
                            loadLeaderboardData();
                        }
                    });
                } else {
                    showSnackbar("Updated Progress: " + challenge.getTitle() + " (" + newProgress + "/" + challenge.getTargetCount() + ")");
                }

                challengesAdapter.setChallengeList(challenges);
                evaluateBadgesAndChallenges();
                break;
            }
        }
    }

    private void evaluateBadgesAndChallenges() {
        if (currentUser == null) return;

        List<String> previousUnlocked = new ArrayList<>(currentUser.getUnlockedBadges());

        ChallengeBadgeManager.checkAndUnlockBadges(currentUser, currentUserLogs,
                (newlyUnlocked, currentUnlocked) -> {
                    if (!isAdded()) return;

                    // Show Snackbar for newly earned badges (FR 3.2)
                    if (newlyUnlocked != null && !newlyUnlocked.isEmpty()) {
                        Set<String> prevSet = new HashSet<>(previousUnlocked);
                        for (String badgeId : newlyUnlocked) {
                            if (!prevSet.contains(badgeId)) {
                                String badgeName = formatBadgeName(badgeId);
                                showSnackbar("🏆 New Badge Unlocked: " + badgeName + "!");
                            }
                        }
                    }

                    List<Badge> badges = dataRepository.getBadgesForUser(currentUser);
                    badgesAdapter.setBadgeList(badges);
                });

        List<Challenge> challenges = dataRepository.getChallenges();
        challengesAdapter.setChallengeList(challenges);
    }

    private void showSnackbar(String message) {
        if (getView() != null) {
            Snackbar.make(getView(), message, Snackbar.LENGTH_LONG)
                    .setBackgroundTint(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_header_dark))
                    .setTextColor(Color.WHITE)
                    .show();
        } else if (getContext() != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private String formatBadgeName(String badgeId) {
        if ("ECO_STARTER".equals(badgeId)) return "Eco-Starter";
        if ("SHUTTLE_HERO".equals(badgeId)) return "Shuttle Hero";
        if ("POWER_SAVER".equals(badgeId)) return "Power Saver";
        if ("WASTE_WARRIOR".equals(badgeId)) return "Waste Warrior";
        if ("QUIZ_MASTER".equals(badgeId)) return "Quiz Master";
        if ("EARTH_GUARDIAN".equals(badgeId)) return "Earth Guardian";
        return badgeId;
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