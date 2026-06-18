package com.example.studyassistant.service;

import com.example.studyassistant.dto.AdminDashboardStatsDto;
import com.example.studyassistant.dto.UserActivitySummaryDto;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.FlashcardSetRepository;
import com.example.studyassistant.repository.HistoryRepository;
import com.example.studyassistant.repository.QuizAttemptDetailRepository;
import com.example.studyassistant.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final HistoryRepository historyRepository;
    private final QuizAttemptDetailRepository quizAttemptDetailRepository;
    private final FlashcardSetRepository flashcardSetRepository;

    public AdminService(
            UserRepository userRepository,
            HistoryRepository historyRepository,
            QuizAttemptDetailRepository quizAttemptDetailRepository,
            FlashcardSetRepository flashcardSetRepository
    ) {
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
        this.quizAttemptDetailRepository = quizAttemptDetailRepository;
        this.flashcardSetRepository = flashcardSetRepository;
    }

    public AdminDashboardStatsDto getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalHistory = historyRepository.count();
        long totalQuizAttempts = quizAttemptDetailRepository.count();
        Double avgQuizScore = quizAttemptDetailRepository.getAverageQuizScore();
        long totalFlashcardSets = flashcardSetRepository.count();

        double safeAvg = avgQuizScore == null ? 0.0 : avgQuizScore;

        return new AdminDashboardStatsDto(
                totalUsers,
                totalHistory,
                totalQuizAttempts,
                Math.round(safeAvg * 100.0) / 100.0,
                totalFlashcardSets
        );
    }

    public List<UserActivitySummaryDto> getUserActivitySummary() {
        return getUserActivitySummary("");
    }

    public List<UserActivitySummaryDto> getUserActivitySummary(String search) {
        String safeSearch = search == null ? "" : search.toLowerCase().trim();

        return userRepository.findAll()
                .stream()
                .filter(user -> safeSearch.isBlank() || user.getEmail().toLowerCase().contains(safeSearch))
                .map(user -> new UserActivitySummaryDto(
                        user.getId(),
                        user.getEmail(),
                        user.getRole(),
                        historyRepository.countByUserId(user.getId()),
                        quizAttemptDetailRepository.countByUserId(user.getId()),
                        flashcardSetRepository.countByUserId(user.getId())
                ))
                .toList();
    }

    public UserActivitySummaryDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserActivitySummaryDto(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                historyRepository.countByUserId(user.getId()),
                quizAttemptDetailRepository.countByUserId(user.getId()),
                flashcardSetRepository.countByUserId(user.getId())
        );
    }

    public void updateUserRole(Long userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(role);
        userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("admin@gmail.com".equalsIgnoreCase(user.getEmail())) {
            throw new RuntimeException("Default admin cannot be deleted");
        }

        userRepository.delete(user);
    }
}