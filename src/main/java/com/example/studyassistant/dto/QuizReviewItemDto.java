package com.example.studyassistant.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class QuizReviewItemDto {

    private String question;

    private List<String> options = new ArrayList<>();

    @JsonProperty("selected_answer")
    private String selectedAnswer;

    @JsonProperty("correct_answer")
    private String correctAnswer;

    @JsonProperty("is_correct")
    private Boolean correct;

    private String explanation;

    public QuizReviewItemDto() {
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getOptions() {
        return options;
    }

    public String getSelectedAnswer() {
        return selectedAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public Boolean getCorrect() {
        return correct;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public void setSelectedAnswer(String selectedAnswer) {
        this.selectedAnswer = selectedAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public void setCorrect(Boolean correct) {
        this.correct = correct;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}