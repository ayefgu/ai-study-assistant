package com.example.studyassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_attempt_details")
public class QuizAttemptDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topicTitle;

    private String difficulty;

    private String language;

    private Integer score;

    private Integer total;

    private Double percent;

    @Lob
    private String details;

    private LocalDateTime date = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public QuizAttemptDetail() {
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