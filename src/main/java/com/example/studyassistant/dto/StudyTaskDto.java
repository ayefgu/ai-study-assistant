package com.example.studyassistant.dto;

public class StudyTaskDto {

    private Long id;
    private Integer weekNumber;
    private Integer dayNumber;
    private String title;
    private String description;
    private Boolean completed;

    public StudyTaskDto() {
    }

    public StudyTaskDto(
            Long id,
            Integer weekNumber,
            Integer dayNumber,
            String title,
            String description,
            Boolean completed
    ) {
        this.id = id;
        this.weekNumber = weekNumber;
        this.dayNumber = dayNumber;
        this.title = title;
        this.description = description;
        this.completed = completed;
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

    public Boolean getCompleted() {
        return completed;
    }

    public boolean isCompleted() {
        return Boolean.TRUE.equals(completed);
    }
}