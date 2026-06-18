package com.example.studyassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "lesson_reviews")
public class LessonReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double quizScore;

    private Integer confidenceLevel;

    @Lob
    private String weakPoints;

    private LocalDate nextReviewDate;

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private StudyTask studyTask;

    public LessonReview() {
    }

    public Long getId() {
        return id;
    }

    public Double getQuizScore() {
        return quizScore;
    }

    public Integer getConfidenceLevel() {
        return confidenceLevel;
    }

    public String getWeakPoints() {
        return weakPoints;
    }

    public LocalDate getNextReviewDate() {
        return nextReviewDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public User getUser() {
        return user;
    }

    public StudyTask getStudyTask() {
        return studyTask;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQuizScore(Double quizScore) {
        this.quizScore = quizScore;
    }

    public void setConfidenceLevel(Integer confidenceLevel) {
        this.confidenceLevel = confidenceLevel;
    }

    public void setWeakPoints(String weakPoints) {
        this.weakPoints = weakPoints;
    }

    public void setNextReviewDate(LocalDate nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setStudyTask(StudyTask studyTask) {
        this.studyTask = studyTask;
    }
}