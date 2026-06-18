package com.example.studyassistant.dto;

public class AdminDashboardStatsDto {

    private long totalUsers;
    private long totalHistory;
    private long totalQuizAttempts;
    private double avgQuizScore;
    private long totalFlashcardSets;

    public AdminDashboardStatsDto() {
    }

    public AdminDashboardStatsDto(
            long totalUsers,
            long totalHistory,
            long totalQuizAttempts,
            double avgQuizScore,
            long totalFlashcardSets
    ) {
        this.totalUsers = totalUsers;
        this.totalHistory = totalHistory;
        this.totalQuizAttempts = totalQuizAttempts;
        this.avgQuizScore = avgQuizScore;
        this.totalFlashcardSets = totalFlashcardSets;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalHistory() {
        return totalHistory;
    }

    public long getTotalQuizAttempts() {
        return totalQuizAttempts;
    }

    public double getAvgQuizScore() {
        return avgQuizScore;
    }

    public long getTotalFlashcardSets() {
        return totalFlashcardSets;
    }
}