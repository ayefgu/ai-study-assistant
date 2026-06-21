package com.example.studyassistant.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "histories")
public class History {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;

    private String title;

    private String language;

    private String mode;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String sourceText;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    private Double score;

    private LocalDateTime date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @PrePersist
    public void prePersist() {
        if (this.date == null) {
            this.date = LocalDateTime.now();
        }
    }

    public History() {
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getLanguage() {
        return language;
    }

    public String getMode() {
        return mode;
    }

    public String getSourceText() {
        return sourceText;
    }

    public String getContent() {
        return content;
    }

    public Double getScore() {
        return score;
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

    public void setType(String type) {
        this.type = type;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setUser(User user) {
        this.user = user;
    }
}