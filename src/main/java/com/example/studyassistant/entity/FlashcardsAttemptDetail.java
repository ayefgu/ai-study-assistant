package com.example.studyassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "flashcards_attempt_details")
public class FlashcardsAttemptDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topicTitle;

    private String language;

    private Integer totalCards;

    private Integer knownCount;

    private Integer learningCount;

    @Lob
    private String details;

    private LocalDateTime date = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public FlashcardsAttemptDetail() {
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

    public String getDetails() {
        return details;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public User getUser() {
        return user;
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

    public void setDetails(String details) {
        this.details = details;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setUser(User user) {
        this.user = user;
    }
}