package com.example.studyassistant.service;

import com.example.studyassistant.dto.HistoryItemDto;
import com.example.studyassistant.entity.History;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.HistoryRepository;
import com.example.studyassistant.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class HistoryService {

    private final HistoryRepository historyRepository;
    private final UserRepository userRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HistoryService(
            HistoryRepository historyRepository,
            UserRepository userRepository
    ) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    public void saveHistory(
            Long userId,
            String type,
            String content,
            Double score,
            String title
    ) {
        saveHistory(userId, type, content, score, title, null, null, null);
    }

    public void saveHistory(
            Long userId,
            String type,
            String content,
            Double score,
            String title,
            String sourceText,
            String language,
            String mode
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        History history = new History();
        history.setUser(user);
        history.setType(type);
        history.setTitle(title);
        history.setContent(content);
        history.setScore(score);
        history.setSourceText(sourceText);
        history.setLanguage(language);
        history.setMode(mode);

        historyRepository.save(history);
    }

    public List<HistoryItemDto> getUserHistory(Long userId, String category) {
        return historyRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .filter(history -> matchesCategory(history, category))
                .map(this::toDto)
                .toList();
    }

    public List<HistoryItemDto> getAllHistory(String category) {
        return historyRepository.findAllByOrderByDateDesc()
                .stream()
                .filter(history -> matchesCategory(history, category))
                .map(this::toDto)
                .toList();
    }

    /*
     * Эти методы нужны для старого AdminController.
     * Не удаляй их, иначе AdminController снова даст compile error.
     */

    public List<HistoryItemDto> getHistoryByUser(Long userId) {
        return getUserHistory(userId, "all");
    }

    public List<HistoryItemDto> getAllHistory() {
        return getAllHistory("all");
    }

    public void deleteHistoryEntryAdmin(Long historyId) {
        deleteHistoryAsAdmin(historyId);
    }

    public History getUserHistoryById(Long historyId, Long userId) {
        History history = historyRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History not found"));

        if (history.getUser() == null || !history.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return history;
    }

    public void deleteUserHistory(Long historyId, Long userId) {
        History history = getUserHistoryById(historyId, userId);
        historyRepository.delete(history);
    }

    public void deleteHistoryAsAdmin(Long historyId) {
        History history = historyRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History not found"));

        historyRepository.delete(history);
    }

    private boolean matchesCategory(History history, String category) {
        if (category == null || category.isBlank() || "all".equalsIgnoreCase(category)) {
            return true;
        }

        String type = history.getType() == null ? "" : history.getType().toLowerCase();

        return switch (category.toLowerCase()) {
            case "study" -> type.contains("study")
                    || type.contains("translate")
                    || type.contains("explanation")
                    || type.contains("summarize")
                    || type.contains("keypoints");

            case "chat" -> type.contains("chat");

            case "quiz" -> type.contains("quiz");

            case "flashcards" -> type.contains("flashcards");

            case "study-plan" -> type.contains("study_plan")
                    || type.contains("study plan");

            default -> true;
        };
    }

    private HistoryItemDto toDto(History history) {
        String content = history.getContent() == null ? "" : history.getContent();

        String preview = content.length() > 350
                ? content.substring(0, 350) + "..."
                : content;

        String type = history.getType() == null ? "UNKNOWN" : history.getType();

        String category = detectCategory(type);

        String title = history.getTitle() == null || history.getTitle().isBlank()
                ? "Untitled"
                : history.getTitle();

        String date = history.getDate() == null
                ? ""
                : history.getDate().format(formatter);

        String email = history.getUser() == null
                ? "Unknown"
                : history.getUser().getEmail();

        boolean resumable = history.getSourceText() != null && !history.getSourceText().isBlank();

        return new HistoryItemDto(
                history.getId(),
                type,
                category,
                title,
                content,
                preview,
                history.getSourceText(),
                history.getLanguage(),
                history.getMode(),
                history.getScore(),
                date,
                email,
                resumable
        );
    }

    private String detectCategory(String type) {
        String safeType = type == null ? "" : type.toLowerCase();

        if (safeType.contains("quiz")) {
            return "Quiz";
        }

        if (safeType.contains("flashcards")) {
            return "Flashcards";
        }

        if (safeType.contains("chat")) {
            return "Chat";
        }

        if (safeType.contains("study_plan") || safeType.contains("study plan")) {
            return "Study Plan";
        }

        return "Study";
    }
}