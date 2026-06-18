package com.example.studyassistant.dto;

public class UserActivitySummaryDto {

    private Long userId;
    private String email;
    private String role;
    private Long historyCount;
    private Long quizCount;
    private Long flashcardSetCount;

    public UserActivitySummaryDto() {
    }

    public UserActivitySummaryDto(
            Long userId,
            String email,
            String role,
            Long historyCount,
            Long quizCount,
            Long flashcardSetCount
    ) {
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.historyCount = historyCount;
        this.quizCount = quizCount;
        this.flashcardSetCount = flashcardSetCount;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public Long getHistoryCount() {
        return historyCount;
    }

    public Long getQuizCount() {
        return quizCount;
    }

    public Long getFlashcardSetCount() {
        return flashcardSetCount;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setHistoryCount(Long historyCount) {
        this.historyCount = historyCount;
    }

    public void setQuizCount(Long quizCount) {
        this.quizCount = quizCount;
    }

    public void setFlashcardSetCount(Long flashcardSetCount) {
        this.flashcardSetCount = flashcardSetCount;
    }
}