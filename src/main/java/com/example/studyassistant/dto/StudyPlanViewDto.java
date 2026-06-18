package com.example.studyassistant.dto;

import java.util.ArrayList;
import java.util.List;

public class StudyPlanViewDto {

    private Long id;
    private String topic;
    private String goal;
    private Integer durationWeeks;
    private Integer sessionsPerWeek;
    private Double hoursPerDay;
    private Double progress;
    private String status;
    private String createdAt;
    private List<StudyTaskDto> tasks = new ArrayList<>();

    public StudyPlanViewDto() {
    }

    public StudyPlanViewDto(
            Long id,
            String topic,
            String goal,
            Integer durationWeeks,
            Integer sessionsPerWeek,
            Double hoursPerDay,
            Double progress,
            String status,
            String createdAt,
            List<StudyTaskDto> tasks
    ) {
        this.id = id;
        this.topic = topic;
        this.goal = goal;
        this.durationWeeks = durationWeeks;
        this.sessionsPerWeek = sessionsPerWeek;
        this.hoursPerDay = hoursPerDay;
        this.progress = progress;
        this.status = status;
        this.createdAt = createdAt;
        this.tasks = tasks;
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

    public String getCreatedAt() {
        return createdAt;
    }

    public List<StudyTaskDto> getTasks() {
        return tasks;
    }
}