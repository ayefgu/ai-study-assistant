package com.example.studyassistant.dto;

public class HistoryItemDto {

    private Long id;
    private String type;
    private String category;
    private String title;
    private String content;
    private String contentPreview;
    private String sourceText;
    private String language;
    private String mode;
    private Double score;
    private String date;
    private String userEmail;
    private boolean resumable;

    public HistoryItemDto(
            Long id,
            String type,
            String category,
            String title,
            String content,
            String contentPreview,
            String sourceText,
            String language,
            String mode,
            Double score,
            String date,
            String userEmail,
            boolean resumable
    ) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.title = title;
        this.content = content;
        this.contentPreview = contentPreview;
        this.sourceText = sourceText;
        this.language = language;
        this.mode = mode;
        this.score = score;
        this.date = date;
        this.userEmail = userEmail;
        this.resumable = resumable;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getContentPreview() {
        return contentPreview;
    }

    public String getSourceText() {
        return sourceText;
    }

    public String getLanguage() {
        return language;
    }

    public String getMode() {
        return mode;
    }

    public Double getScore() {
        return score;
    }

    public String getDate() {
        return date;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public boolean isResumable() {
        return resumable;
    }
}