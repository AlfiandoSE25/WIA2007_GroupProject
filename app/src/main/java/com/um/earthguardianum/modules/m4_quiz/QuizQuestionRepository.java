package com.um.earthguardianum.modules.m4_quiz;

import com.um.earthguardianum.core.models.ClimateCard;
import com.um.earthguardianum.core.models.QuizQuestion;
import com.um.earthguardianum.core.repository.DataRepository;

import java.util.List;

public class QuizQuestionRepository {

    public static List<ClimateCard> getEducationCards() {
        return DataRepository.getInstance().getClimateCards();
    }

    public static List<QuizQuestion> getDailyQuestions(String dateKey) {
        return DataRepository.getInstance().getDailyQuizQuestions(dateKey);
    }
}