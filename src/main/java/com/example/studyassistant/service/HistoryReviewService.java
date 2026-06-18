package com.example.studyassistant.service;

import com.example.studyassistant.dto.FlashcardReviewItemDto;
import com.example.studyassistant.dto.FlashcardsAttemptViewDto;
import com.example.studyassistant.dto.QuizAttemptViewDto;
import com.example.studyassistant.dto.QuizReviewItemDto;
import com.example.studyassistant.entity.FlashcardsAttemptDetail;
import com.example.studyassistant.entity.QuizAttemptDetail;
import com.example.studyassistant.repository.FlashcardsAttemptDetailRepository;
import com.example.studyassistant.repository.QuizAttemptDetailRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class HistoryReviewService {

    private final QuizAttemptDetailRepository quizAttemptDetailRepository;
    private final FlashcardsAttemptDetailRepository flashcardsAttemptDetailRepository;
    private final ObjectMapper objectMapper;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HistoryReviewService(
            QuizAttemptDetailRepository quizAttemptDetailRepository,
            FlashcardsAttemptDetailRepository flashcardsAttemptDetailRepository,
            ObjectMapper objectMapper
    ) {
        this.quizAttemptDetailRepository = quizAttemptDetailRepository;
        this.flashcardsAttemptDetailRepository = flashcardsAttemptDetailRepository;
        this.objectMapper = objectMapper;
    }

    public List<QuizAttemptViewDto> getQuizAttempts(Long userId) {
        return quizAttemptDetailRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toQuizDto)
                .toList();
    }

    public List<FlashcardsAttemptViewDto> getFlashcardsAttempts(Long userId) {
        return flashcardsAttemptDetailRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toFlashcardsDto)
                .toList();
    }

    public void deleteQuizAttempt(Long attemptId, Long userId) {
        QuizAttemptDetail attempt = quizAttemptDetailRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Quiz attempt not found"));

        if (!attempt.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        quizAttemptDetailRepository.delete(attempt);
    }

    public void deleteFlashcardsAttempt(Long attemptId, Long userId) {
        FlashcardsAttemptDetail attempt = flashcardsAttemptDetailRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Flashcards attempt not found"));

        if (!attempt.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        flashcardsAttemptDetailRepository.delete(attempt);
    }

    public void deleteQuizAttemptAdmin(Long attemptId) {
        QuizAttemptDetail attempt = quizAttemptDetailRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Quiz attempt not found"));

        quizAttemptDetailRepository.delete(attempt);
    }

    public void deleteFlashcardsAttemptAdmin(Long attemptId) {
        FlashcardsAttemptDetail attempt = flashcardsAttemptDetailRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Flashcards attempt not found"));

        flashcardsAttemptDetailRepository.delete(attempt);
    }

    private QuizAttemptViewDto toQuizDto(QuizAttemptDetail attempt) {
        List<QuizReviewItemDto> details = parseQuizDetails(attempt.getDetails());

        return new QuizAttemptViewDto(
                attempt.getId(),
                attempt.getTopicTitle() == null ? "Untitled Quiz Topic" : attempt.getTopicTitle(),
                attempt.getDifficulty(),
                attempt.getLanguage(),
                attempt.getScore(),
                attempt.getTotal(),
                attempt.getPercent(),
                attempt.getDate() == null ? "" : attempt.getDate().format(formatter),
                details
        );
    }

    private FlashcardsAttemptViewDto toFlashcardsDto(FlashcardsAttemptDetail attempt) {
        List<FlashcardReviewItemDto> details = parseFlashcardsDetails(attempt.getDetails());

        return new FlashcardsAttemptViewDto(
                attempt.getId(),
                attempt.getTopicTitle() == null ? "Untitled Flashcards Topic" : attempt.getTopicTitle(),
                attempt.getLanguage(),
                attempt.getTotalCards(),
                attempt.getKnownCount(),
                attempt.getLearningCount(),
                attempt.getDate() == null ? "" : attempt.getDate().format(formatter),
                details
        );
    }

    private List<QuizReviewItemDto> parseQuizDetails(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(
                    json,
                    new TypeReference<List<QuizReviewItemDto>>() {}
            );
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private List<FlashcardReviewItemDto> parseFlashcardsDetails(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(
                    json,
                    new TypeReference<List<FlashcardReviewItemDto>>() {}
            );
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}