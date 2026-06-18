package com.example.studyassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "study_plans")
public class StudyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topic;

    @Lob
    private String goal;

    private Integer durationWeeks;

    private Integer sessionsPerWeek;

    private Double hoursPerDay;

    private Double progress = 0.0;

    private String status = "active";

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "studyPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudyTask> tasks = new ArrayList<>();

    public StudyPlan() {
    }

    public Long getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public String getGoal() {
        return goal;
    }

    public Integer getDurationWeeks() {
        return durationWeeks;
    }

    public Integer getSessionsPerWeek() {
        return sessionsPerWeek;
    }

    public Double getHoursPerDay() {
        return hoursPerDay;
    }

    public Double getProgress() {
        return progress;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public User getUser() {
        return user;
    }

    public List<StudyTask> getTasks() {
        return tasks;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public void setDurationWeeks(Integer durationWeeks) {
        this.durationWeeks = durationWeeks;
    }

    public void setSessionsPerWeek(Integer sessionsPerWeek) {
        this.sessionsPerWeek = sessionsPerWeek;
    }

    public void setHoursPerDay(Double hoursPerDay) {
        this.hoursPerDay = hoursPerDay;
    }

    public void setProgress(Double progress) {
        this.progress = progress;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setTasks(List<StudyTask> tasks) {
        this.tasks = tasks;
    }
}