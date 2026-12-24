package com.um.earthguardianum.core.repository;

import com.um.earthguardianum.core.models.Badge;
import com.um.earthguardianum.core.models.Challenge;
import com.um.earthguardianum.core.models.ClimateCard;
import com.um.earthguardianum.core.models.FacultyScore;
import com.um.earthguardianum.core.models.QuizQuestion;
import com.um.earthguardianum.core.models.User;

import java.util.List;

public class DataRepository {

    private static DataRepository instance;
    private final PointsManager pointsManager;

    private DataRepository() {
        pointsManager = PointsManager.getInstance();
    }

    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    public void addEcoPoints(User user, int points, double co2Saved, String sourceAction, PointsManager.OnPointsUpdatedCallback callback) {
        pointsManager.addEcoPoints(user, points, co2Saved, sourceAction, callback);
    }

    public List<FacultyScore> getFacultyLeaderboard() {
        return pointsManager.getFacultyLeaderboard();
    }

    public List<Badge> getBadgesForUser(User user) {
        return pointsManager.getBadgesForUser(user);
    }

    public List<Challenge> getChallenges() {
        return pointsManager.getChallenges();
    }

    public List<ClimateCard> getClimateCards() {
        return pointsManager.getClimateCards();
    }

    public List<QuizQuestion> getDailyQuizQuestions(String dateKey) {
        return pointsManager.getDailyQuizQuestions(dateKey);
    }
}