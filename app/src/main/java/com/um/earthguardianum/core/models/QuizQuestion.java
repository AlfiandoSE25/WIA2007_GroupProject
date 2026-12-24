package com.um.earthguardianum.core.models;

import java.util.ArrayList;
import java.util.List;

public class QuizQuestion {
    private int id;
    private String questionText;
    private List<String> options;
    private int correctIndex;
    private String explanation;
    private String category;

    public QuizQuestion() {
        this.options = new ArrayList<>();
    }

    public QuizQuestion(int id, String questionText, List<String> options,
                        int correctIndex, String explanation, String category) {
        this.id = id;
        this.questionText = questionText;
        this.options = options != null ? options : new ArrayList<>();
        this.correctIndex = correctIndex;
        this.explanation = explanation;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public int getCorrectIndex() { return correctIndex; }
    public void setCorrectIndex(int correctIndex) { this.correctIndex = correctIndex; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}