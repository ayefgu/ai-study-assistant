package com.example.studyassistant.dto;

public class StudyMaterialDto {

    private Long id;
    private String title;
    private String category;
    private String tags;
    private String contentPreview;
    private String uploadedByEmail;
    private String createdAt;

    public StudyMaterialDto() {
    }

    public StudyMaterialDto(
            Long id,
            String title,
            String category,
            String tags,
            String contentPreview,
            String uploadedByEmail,
            String createdAt
    ) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.tags = tags;
        this.contentPreview = contentPreview;
        this.uploadedByEmail = uploadedByEmail;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getTags() {
        return tags;
    }

    public String getContentPreview() {
        return contentPreview;
    }

    public String getUploadedByEmail() {
        return uploadedByEmail;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}