package com.example.studyassistant.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class QuizQuestionDto implements Serializable {

    private String question;
    private List<String> options = new ArrayList<>();
    private String answer;
    private String explanation;

    public QuizQuestionDto() {
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getOptions() {
        return options;
    }

    public String getAnswer() {
        return answer;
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

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}