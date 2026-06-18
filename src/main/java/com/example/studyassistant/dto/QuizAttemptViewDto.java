package com.example.studyassistant.dto;

import java.util.ArrayList;
import java.util.List;

public class QuizAttemptViewDto {

    private Long id;
    private String topicTitle;
    private String difficulty;
    private String language;
    private Integer score;
    private Integer total;
    private Double percent;
    private String date;
    private List<QuizReviewItemDto> details = new ArrayList<>();

    public QuizAttemptViewDto() {
    }

    public QuizAttemptViewDto(
            Long id,
            String topicTitle,
            String difficulty,
            String language,
            Integer score,
            Integer total,
            Double percent,
            String date,
            List<QuizReviewItemDto> details
    ) {
        this.id = id;
        this.topicTitle = topicTitle;
        this.difficulty = difficulty;
        this.language = language;
        this.score = score;
        this.total = total;
        this.percent = percent;
        this.date = date;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public String getTopicTitle() {
        return topicTitle;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getLanguage() {
        return language;
    }

    public Integer getScore() {
        return score;
    }

    public Integer getTotal() {
        return total;
    }

    public Double getPercent() {
        return percent;
    }

    public String getDate() {
        return date;
    }

    public List<QuizReviewItemDto> getDetails() {
        return details;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTopicTitle(String topicTitle) {
        this.topicTitle = topicTitle;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public void setPercent(Double percent) {
        this.percent = percent;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setDetails(List<QuizReviewItemDto> details) {
        this.details = details;
    }
}