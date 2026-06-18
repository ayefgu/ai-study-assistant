package com.example.studyassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_tasks")
public class StudyTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer weekNumber;

    private Integer dayNumber;

    private String title;

    @Lob
    private String description;

    private LocalDate taskDate;

    private Boolean isCompleted = false;

    private LocalDateTime completionDate;

    private Boolean reviewRequired = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private StudyPlan studyPlan;

    public StudyTask() {
    }

    public Long getId() {
        return id;
    }

    public Integer getWeekNumber() {
        return weekNumber;
    }

    public Integer getDayNumber() {
        return dayNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getTaskDate() {
        return taskDate;
    }

    public Boolean getCompleted() {
        return isCompleted;
    }

    public LocalDateTime getCompletionDate() {
        return completionDate;
    }

    public Boolean getReviewRequired() {
        return reviewRequired;
    }

    public StudyPlan getStudyPlan() {
        return studyPlan;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setWeekNumber(Integer weekNumber) {
        this.weekNumber = weekNumber;
    }

    public void setDayNumber(Integer dayNumber) {
        this.dayNumber = dayNumber;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public void setCompleted(Boolean completed) {
        isCompleted = completed;
    }

    public void setCompletionDate(LocalDateTime completionDate) {
        this.completionDate = completionDate;
    }

    public void setReviewRequired(Boolean reviewRequired) {
        this.reviewRequired = reviewRequired;
    }

    public void setStudyPlan(StudyPlan studyPlan) {
        this.studyPlan = studyPlan;
    }
}