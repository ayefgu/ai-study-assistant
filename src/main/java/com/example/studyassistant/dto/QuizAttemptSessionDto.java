package com.example.studyassistant.dto;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizAttemptSessionDto implements Serializable {

    private List<QuizQuestionDto> quizData;
    private Map<Integer, String> answers = new HashMap<>();

    private boolean checked = false;

    private int score = 0;
    private int total = 0;
    private int percent = 0;

    private String difficulty;
    private String language;
    private String sourceText;
    private String feedbackMessage;

    public QuizAttemptSessionDto() {
    }

    public QuizAttemptSessionDto(
            List<QuizQuestionDto> quizData,
            String difficulty,
            String language,
            String sourceText
    ) {
        this.quizData = quizData;
        this.difficulty = difficulty;
        this.language = language;
        this.sourceText = sourceText;
        this.total = quizData == null ? 0 : quizData.size();
    }

    public List<QuizQuestionDto> getQuizData() {
        return quizData;
    }

    public Map<Integer, String> getAnswers() {
        return answers;
    }

    public boolean isChecked() {
        return checked;
    }

    public int getScore() {
        return score;
    }

    public int getTotal() {
        return total;
    }

    public int getPercent() {
        return percent;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getLanguage() {
        return language;
    }

    public String getSourceText() {
        return sourceText;
    }

    public String getFeedbackMessage() {
        return feedbackMessage;
    }

    public void setQuizData(List<QuizQuestionDto> quizData) {
        this.quizData = quizData;
    }

    public void setAnswers(Map<Integer, String> answers) {
        this.answers = answers;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }

    public void setFeedbackMessage(String feedbackMessage) {
        this.feedbackMessage = feedbackMessage;
    }
}