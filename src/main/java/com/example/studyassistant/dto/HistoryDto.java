package com.example.studyassistant.dto;

public class HistoryDto {

    private Long id;
    private String type;
    private String content;
    private Double score;
    private String title;
    private String date;

    public HistoryDto() {
    }

    public HistoryDto(Long id, String type, String content, Double score, String title, String date) {
        this.id = id;
        this.type = type;
        this.content = content;
        this.score = score;
        this.title = title;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public Double getScore() {
        return score;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }
}