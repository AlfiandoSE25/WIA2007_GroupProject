package com.um.earthguardianum.modules.m4_quiz;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseUser;

import com.um.earthguardianum.MainActivity;
import com.um.earthguardianum.R;
import com.um.earthguardianum.core.models.ClimateCard;
import com.um.earthguardianum.core.models.QuizQuestion;
import com.um.earthguardianum.core.models.User;
import com.um.earthguardianum.core.repository.DataRepository;
import com.um.earthguardianum.core.repository.PointsManager;
import com.um.earthguardianum.core.services.FirebaseService;
import com.um.earthguardianum.modules.m3_gamification.LeaderboardFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuizEducationFragment extends Fragment {

    private static final String PREFS_NAME = "earth_guardian_quiz_prefs";
    private static final String KEY_LAST_QUIZ_DATE = "last_completed_quiz_date";

    private TextView tvCardPageIndicator;
    private ViewPager2 vpEducationCards;
    private MaterialButton btnPrevCard, btnNextCard;

    private MaterialCardView cardQuizCompleted, cardQuizActive, cardQuizExplanation;
    private TextView tvCompletedPointsEarned, tvQuizCategoryTag, tvQuizProgressText,
            tvQuizQuestion, tvExplanationText;
    private LinearProgressIndicator progressQuiz;
    private MaterialButton btnOption1, btnOption2, btnOption3, btnOption4, btnNextQuestion, btnRetakeReview;

    private final List<MaterialButton> optionButtons = new ArrayList<>();
    private EducationCardAdapter cardAdapter;

    private FirebaseService firebaseService;
    private DataRepository dataRepository;
    private User currentUser;
    private String todayDateStr;

    private List<QuizQuestion> dailyQuestions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int correctCount = 0;
    private boolean answerSelected = false;
    private boolean isPracticeMode = false;

    public QuizEducationFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_education, container, false);

        firebaseService = FirebaseService.getInstance();
        dataRepository = DataRepository.getInstance();
        todayDateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        tvCardPageIndicator = view.findViewById(R.id.tv_card_page_indicator);
        vpEducationCards = view.findViewById(R.id.vp_education_cards);
        btnPrevCard = view.findViewById(R.id.btn_prev_card);
        btnNextCard = view.findViewById(R.id.btn_next_card);

        cardQuizCompleted = view.findViewById(R.id.card_quiz_completed);
        cardQuizActive = view.findViewById(R.id.card_quiz_active);
        cardQuizExplanation = view.findViewById(R.id.card_quiz_explanation);

        tvCompletedPointsEarned = view.findViewById(R.id.tv_completed_points_earned);
        tvQuizCategoryTag = view.findViewById(R.id.tv_quiz_category_tag);
        tvQuizProgressText = view.findViewById(R.id.tv_quiz_progress_text);
        tvQuizQuestion = view.findViewById(R.id.tv_quiz_question);
        tvExplanationText = view.findViewById(R.id.tv_explanation_text);
        progressQuiz = view.findViewById(R.id.progress_quiz);

        btnOption1 = view.findViewById(R.id.btn_option_1);
        btnOption2 = view.findViewById(R.id.btn_option_2);
        btnOption3 = view.findViewById(R.id.btn_option_3);
        btnOption4 = view.findViewById(R.id.btn_option_4);
        btnNextQuestion = view.findViewById(R.id.btn_next_question);
        btnRetakeReview = view.findViewById(R.id.btn_retake_quiz_review);

        optionButtons.clear();
        optionButtons.add(btnOption1);
        optionButtons.add(btnOption2);
        optionButtons.add(btnOption3);
        optionButtons.add(btnOption4);

        setupEducationCards();
        setupOptionClickListeners();

        btnNextQuestion.setOnClickListener(v -> handleNextButtonClick());
        btnRetakeReview.setOnClickListener(v -> startPracticeQuiz());

        loadUserData();

        return view;
    }

    private void setupEducationCards() {
        if (vpEducationCards == null) return;
        cardAdapter = new EducationCardAdapter();
        vpEducationCards.setAdapter(cardAdapter);
        List<ClimateCard> cards = dataRepository != null ? dataRepository.getClimateCards() : new ArrayList<>();
        if (cards == null) cards = new ArrayList<>();
        cardAdapter.setCardList(cards);

        final int cardCount = cards.size();
        if (tvCardPageIndicator != null) {
            tvCardPageIndicator.setText(String.format(Locale.US, "1 / %d", Math.max(1, cardCount)));
        }

        if (btnPrevCard != null) {
            btnPrevCard.setEnabled(false);
            btnPrevCard.setOnClickListener(v -> {
                int current = vpEducationCards.getCurrentItem();
                if (current > 0) {
                    vpEducationCards.setCurrentItem(current - 1, true);
                }
            });
        }

        if (btnNextCard != null) {
            btnNextCard.setEnabled(cardCount > 1);
            btnNextCard.setOnClickListener(v -> {
                int current = vpEducationCards.getCurrentItem();
                if (current < cardAdapter.getItemCount() - 1) {
                    vpEducationCards.setCurrentItem(current + 1, true);
                }
            });
        }

        vpEducationCards.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (tvCardPageIndicator != null) {
                    tvCardPageIndicator.setText(String.format(Locale.US, "%d / %d", position + 1, Math.max(1, cardCount)));
                }
                if (btnPrevCard != null) {
                    btnPrevCard.setEnabled(position > 0);
                }
                if (btnNextCard != null) {
                    btnNextCard.setEnabled(position < cardCount - 1);
                }
            }
        });
    }

    private void loadUserData() {
        FirebaseUser fbUser = firebaseService.getAuth().getCurrentUser();
        if (fbUser == null) {
            currentUser = new User("local_guest", "UM Student", "student@um.edu.my",
                    "Faculty of Computer Science & Information Technology (FSKTM)", "On-Campus", 100, 5.0);
            checkQuizCompletionStatus();
            return;
        }

        firebaseService.getUserRef(fbUser.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    if (!isAdded()) return;
                    try {
                        currentUser = snapshot.toObject(User.class);
                    } catch (Exception e) {
                        currentUser = null;
                    }
                    if (currentUser == null) {
                        currentUser = new User(fbUser.getUid(), fbUser.getDisplayName(), fbUser.getEmail(),
                                "Faculty of Computer Science & Information Technology (FSKTM)", "On-Campus", 0, 0.0);
                    }
                    checkQuizCompletionStatus();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    currentUser = new User(fbUser.getUid(), "UM Student", fbUser.getEmail(),
                            "Faculty of Computer Science & Information Technology (FSKTM)", "On-Campus", 0, 0.0);
                    checkQuizCompletionStatus();
                });
    }

    private void checkQuizCompletionStatus() {
        if (currentUser == null) return;
        Context context = getContext();
        if (context == null) return;

        // FR 4.2: Check daily completion date in SharedPreferences and user profile
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lastCompletedPrefs = prefs.getString(KEY_LAST_QUIZ_DATE, "");
        String lastCompletedUser = currentUser.getLastQuizDate() != null ? currentUser.getLastQuizDate() : "";

        boolean completedToday = todayDateStr.equals(lastCompletedPrefs) || todayDateStr.equals(lastCompletedUser);

        if (!isPracticeMode && completedToday) {
            cardQuizCompleted.setVisibility(View.VISIBLE);
            cardQuizActive.setVisibility(View.GONE);
            tvCompletedPointsEarned.setText("✅ Today's Daily Quiz Completed (+40 Pts Earned)");
        } else {
            startNewQuiz();
        }
    }

    private void startNewQuiz() {
        isPracticeMode = false;
        cardQuizCompleted.setVisibility(View.GONE);
        cardQuizActive.setVisibility(View.VISIBLE);

        dailyQuestions = dataRepository.getDailyQuizQuestions(todayDateStr);
        currentQuestionIndex = 0;
        correctCount = 0;

        renderQuestion(0);
    }

    private void startPracticeQuiz() {
        isPracticeMode = true;
        cardQuizCompleted.setVisibility(View.GONE);
        cardQuizActive.setVisibility(View.VISIBLE);

        dailyQuestions = dataRepository.getDailyQuizQuestions(todayDateStr);
        currentQuestionIndex = 0;
        correctCount = 0;

        renderQuestion(0);
    }

    private void renderQuestion(int index) {
        if (index < 0 || index >= dailyQuestions.size()) return;

        QuizQuestion q = dailyQuestions.get(index);
        answerSelected = false;

        tvQuizCategoryTag.setText(q.getCategory());
        tvQuizProgressText.setText(String.format(Locale.US, "Question %d of %d", index + 1, dailyQuestions.size()));

        int progress = (int) ((((double) (index + 1)) / dailyQuestions.size()) * 100);
        progressQuiz.setProgressCompat(progress, true);

        tvQuizQuestion.setText(q.getQuestionText());

        cardQuizExplanation.setVisibility(View.GONE);
        btnNextQuestion.setEnabled(false);

        if (index == dailyQuestions.size() - 1) {
            btnNextQuestion.setText("Submit & Complete Quiz 🎉");
        } else {
            btnNextQuestion.setText("Next Question ➔");
        }

        List<String> options = q.getOptions();
        for (int i = 0; i < optionButtons.size(); i++) {
            MaterialButton btn = optionButtons.get(i);
            if (i < options.size()) {
                btn.setVisibility(View.VISIBLE);
                btn.setText(options.get(i));
                btn.setEnabled(true);
                resetButtonStyle(btn);
            } else {
                btn.setVisibility(View.GONE);
            }
        }
    }

    private void resetButtonStyle(MaterialButton btn) {
        btn.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_card_bg)));
        btn.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_text_dark));
        btn.setStrokeColor(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_outline)));
        btn.setStrokeWidth(2);
    }

    private void setupOptionClickListeners() {
        for (int i = 0; i < optionButtons.size(); i++) {
            final int selectedIdx = i;
            optionButtons.get(i).setOnClickListener(v -> onOptionSelected(selectedIdx));
        }
    }

    private void onOptionSelected(int selectedIndex) {
        if (answerSelected || currentQuestionIndex >= dailyQuestions.size()) return;
        answerSelected = true;

        QuizQuestion q = dailyQuestions.get(currentQuestionIndex);
        int correctIndex = q.getCorrectIndex();

        for (MaterialButton btn : optionButtons) {
            btn.setEnabled(false);
        }

        if (selectedIndex == correctIndex) {
            correctCount++;
            MaterialButton correctBtn = optionButtons.get(selectedIndex);
            correctBtn.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_header)));
            correctBtn.setTextColor(Color.WHITE);
            correctBtn.setStrokeWidth(0);
            correctBtn.setText(correctBtn.getText() + "  ✅");
        } else {
            MaterialButton wrongBtn = optionButtons.get(selectedIndex);
            wrongBtn.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_error_fill)));
            wrongBtn.setTextColor(Color.WHITE);
            wrongBtn.setStrokeWidth(0);
            wrongBtn.setText(wrongBtn.getText() + "  ❌");

            if (correctIndex >= 0 && correctIndex < optionButtons.size()) {
                MaterialButton correctBtn = optionButtons.get(correctIndex);
                correctBtn.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), com.um.earthguardianum.R.color.eco_header)));
                correctBtn.setTextColor(Color.WHITE);
                correctBtn.setStrokeWidth(0);
                correctBtn.setText(correctBtn.getText() + "  ✅");
            }
        }

        tvExplanationText.setText(q.getExplanation());
        cardQuizExplanation.setVisibility(View.VISIBLE);
        btnNextQuestion.setEnabled(true);
    }

    private void handleNextButtonClick() {
        if (currentQuestionIndex < dailyQuestions.size() - 1) {
            currentQuestionIndex++;
            renderQuestion(currentQuestionIndex);
        } else {
            completeQuizAndAwardPoints();
        }
    }

    private void completeQuizAndAwardPoints() {
        // FR 4.3: Calculate bonus points
        final int totalBonusPoints = (correctCount * 10) + 10;

        if (isPracticeMode) {
            showQuizSummaryDialog(totalBonusPoints, true);
            return;
        }

        if (currentUser == null) {
            currentUser = new User("guest", "UM Student", "student@um.edu.my",
                    "Faculty of Computer Science & Information Technology (FSKTM)", "On-Campus", 0, 0.0);
        }

        Context context = getContext();
        if (context != null) {
            // Save daily completion date in SharedPreferences
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_LAST_QUIZ_DATE, todayDateStr).apply();
        }

        currentUser.setLastQuizDate(todayDateStr);

        btnNextQuestion.setEnabled(false);
        btnNextQuestion.setText("Saving Reward...");

        // Synchronized repository call updating user score & affiliated UM Faculty total
        dataRepository.addEcoPoints(currentUser, totalBonusPoints, 0.20, "QUIZ", new PointsManager.OnPointsUpdatedCallback() {
            @Override
            public void onSuccess(int updatedUserPoints, int updatedFacultyPoints) {
                if (!isAdded()) return;
                showQuizSummaryDialog(totalBonusPoints, false);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                Context ctx = getContext();
                if (ctx != null) {
                    Toast.makeText(ctx, "Saved locally: " + errorMessage, Toast.LENGTH_SHORT).show();
                }
                showQuizSummaryDialog(totalBonusPoints, false);
            }
        });
    }

    private void showQuizSummaryDialog(int pointsEarned, boolean practice) {
        Context context = getContext();
        if (context == null) return;

        String msg = practice
                ? String.format(Locale.US, "You got %d/3 questions correct in Practice Mode!", correctCount)
                : String.format(Locale.US,
                "Awesome job! You got %d/3 questions correct.\n\n" +
                        "🏆 Earned: +%d Eco-Points\n" +
                        "🌱 Added to your personal score & affiliated UM Faculty total!",
                correctCount, pointsEarned);

        new AlertDialog.Builder(context)
                .setTitle(practice ? "Practice Complete!" : "🎉 Daily Quiz Complete!")
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton("View Faculty Leaderboard", (dialog, which) -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).loadFragment(new LeaderboardFragment(), false);
                    }
                })
                .setNegativeButton("Done", (dialog, which) -> {
                    cardQuizCompleted.setVisibility(View.VISIBLE);
                    cardQuizActive.setVisibility(View.GONE);
                    tvCompletedPointsEarned.setText(String.format(Locale.US, "✅ Today's Quiz Complete (+%d Pts Earned)", pointsEarned));
                })
                .show();
    }
}