package com.example.studyassistant.dto;

import java.util.ArrayList;
import java.util.List;

public class FlashcardsAttemptViewDto {

    private Long id;
    private String topicTitle;
    private String language;
    private Integer totalCards;
    private Integer knownCount;
    private Integer learningCount;
    private String date;
    private List<FlashcardReviewItemDto> details = new ArrayList<>();

    public FlashcardsAttemptViewDto() {
    }

    public FlashcardsAttemptViewDto(
            Long id,
            String topicTitle,
            String language,
            Integer totalCards,
            Integer knownCount,
            Integer learningCount,
            String date,
            List<FlashcardReviewItemDto> details
    ) {
        this.id = id;
        this.topicTitle = topicTitle;
        this.language = language;
        this.totalCards = totalCards;
        this.knownCount = knownCount;
        this.learningCount = learningCount;
        this.date = date;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public String getTopicTitle() {
        return topicTitle;
    }

    public String getLanguage() {
        return language;
    }

    public Integer getTotalCards() {
        return totalCards;
    }

    public Integer getKnownCount() {
        return knownCount;
    }

    public Integer getLearningCount() {
        return learningCount;
    }

    public String getDate() {
        return date;
    }

    public List<FlashcardReviewItemDto> getDetails() {
        return details;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTopicTitle(String topicTitle) {
        this.topicTitle = topicTitle;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setTotalCards(Integer totalCards) {
        this.totalCards = totalCards;
    }

    public void setKnownCount(Integer knownCount) {
        this.knownCount = knownCount;
    }

    public void setLearningCount(Integer learningCount) {
        this.learningCount = learningCount;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setDetails(List<FlashcardReviewItemDto> details) {
        this.details = details;
    }
}