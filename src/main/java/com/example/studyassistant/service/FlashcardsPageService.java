package com.example.studyassistant.service;

import com.example.studyassistant.dto.FlashcardDto;
import com.example.studyassistant.dto.FlashcardsSessionDto;
import com.example.studyassistant.entity.Flashcard;
import com.example.studyassistant.entity.FlashcardSet;
import com.example.studyassistant.entity.FlashcardsAttemptDetail;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.FlashcardRepository;
import com.example.studyassistant.repository.FlashcardSetRepository;
import com.example.studyassistant.repository.FlashcardsAttemptDetailRepository;
import com.example.studyassistant.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FlashcardsPageService {

    private final OpenAiService openAiService;
    private final UserRepository userRepository;
    private final FlashcardSetRepository flashcardSetRepository;
    private final FlashcardRepository flashcardRepository;
    private final FlashcardsAttemptDetailRepository flashcardsAttemptDetailRepository;
    private final StudyPageService studyPageService;
    private final HistorySaveService historySaveService;
    private final ObjectMapper objectMapper;

    public FlashcardsPageService(
            OpenAiService openAiService,
            UserRepository userRepository,
            FlashcardSetRepository flashcardSetRepository,
            FlashcardRepository flashcardRepository,
            FlashcardsAttemptDetailRepository flashcardsAttemptDetailRepository,
            StudyPageService studyPageService,
            HistorySaveService historySaveService,
            ObjectMapper objectMapper
    ) {
        this.openAiService = openAiService;
        this.userRepository = userRepository;
        this.flashcardSetRepository = flashcardSetRepository;
        this.flashcardRepository = flashcardRepository;
        this.flashcardsAttemptDetailRepository = flashcardsAttemptDetailRepository;
        this.studyPageService = studyPageService;
        this.historySaveService = historySaveService;
        this.objectMapper = objectMapper;
    }

    public FlashcardsSessionDto generateFlashcards(
            Long userId,
            String sourceText,
            int cardCount,
            String language
    ) {
        if (sourceText == null || sourceText.isBlank()) {
            throw new RuntimeException("Source text is empty. Upload a valid TXT or PDF file.");
        }

        String safeText = sourceText.trim();

        if (safeText.length() > 12000) {
            safeText = safeText.substring(0, 12000);
        }

        String prompt = """
                You are a flashcards generator.

                Create exactly %d flashcards based ONLY on the study material below.

                STRICT RULES:
                - Use ONLY information from the study material.
                - Do NOT create random flashcards.
                - Do NOT add facts that are not in the material.
                - Write BOTH front and back in %s.
                - Even if the source text is in another language, output everything in %s.
                - Return ONLY valid JSON.
                - Do NOT use markdown.
                - Do NOT write anything before or after JSON.

                JSON FORMAT:
                [
                  {
                    "front": "question or key term",
                    "back": "answer or explanation"
                  }
                ]

                STUDY MATERIAL:
                \"\"\"
                %s
                \"\"\"
                """.formatted(cardCount, language, language, safeText);

        String raw = openAiService.generateText(prompt);
        String json = extractJsonArray(raw);

        List<FlashcardDto> generatedCards;

        try {
            generatedCards = objectMapper.readValue(
                    json,
                    new TypeReference<List<FlashcardDto>>() {}
            );

            if (generatedCards == null || generatedCards.isEmpty()) {
                throw new RuntimeException("No flashcards created");
            }

        } catch (Exception e) {
            throw new RuntimeException("Flashcards format error. AI did not return valid JSON.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FlashcardSet set = new FlashcardSet();
        set.setUser(user);
        set.setSourceText(sourceText);
        flashcardSetRepository.save(set);

        List<FlashcardDto> savedCards = new ArrayList<>();

        for (FlashcardDto dto : generatedCards) {
            Flashcard flashcard = new Flashcard();
            flashcard.setUser(user);
            flashcard.setFlashcardSet(set);
            flashcard.setFront(dto.getFront());
            flashcard.setBack(dto.getBack());
            flashcard.setStatus("new");

            Flashcard saved = flashcardRepository.save(flashcard);

            savedCards.add(new FlashcardDto(
                    saved.getId(),
                    saved.getFront(),
                    saved.getBack(),
                    saved.getStatus()
            ));
        }

        return new FlashcardsSessionDto(set.getId(), savedCards, sourceText, language);
    }

    public FlashcardsSessionDto markCurrentCard(
            FlashcardsSessionDto sessionDto,
            Long userId,
            String status
    ) {
        FlashcardDto currentCard = sessionDto.getCurrentCard();

        if (currentCard == null) {
            throw new RuntimeException("No active flashcard");
        }

        String safeStatus = "known".equalsIgnoreCase(status) ? "known" : "learning";

        currentCard.setStatus(safeStatus);

        flashcardRepository.findById(currentCard.getId()).ifPresent(card -> {
            if (card.getUser().getId().equals(userId)) {
                card.setStatus(safeStatus);
                flashcardRepository.save(card);
            }
        });

        int nextIndex = sessionDto.getIndex() + 1;

        if (nextIndex >= sessionDto.getCards().size()) {
            sessionDto.setFinished(true);
            sessionDto.setShowBack(false);
        } else {
            sessionDto.setIndex(nextIndex);
            sessionDto.setShowBack(false);
        }

        return sessionDto;
    }

    public void saveFinishedAttemptIfNeeded(Long userId, FlashcardsSessionDto activeSet) {
        if (activeSet == null || !activeSet.isFinished() || activeSet.isSavedToDb()) {
            return;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String title = studyPageService.generateHistoryTitle(
                activeSet.getSourceText(),
                activeSet.getLanguage()
        );

        String detailsJson = buildReviewDetailsJson(activeSet);
        String historyContent = buildFlashcardsHistoryContent(activeSet);

        FlashcardsAttemptDetail detail = new FlashcardsAttemptDetail();
        detail.setUser(user);
        detail.setTopicTitle(title);
        detail.setLanguage(activeSet.getLanguage());
        detail.setTotalCards(activeSet.getTotalCards());
        detail.setKnownCount(activeSet.getKnownCount());
        detail.setLearningCount(activeSet.getLearningCount());
        detail.setDetails(detailsJson);

        flashcardsAttemptDetailRepository.save(detail);

        historySaveService.saveHistory(
                user,
                "FLASHCARDS",
                title,
                historyContent,
                null
        );

        activeSet.setSavedToDb(true);
    }

    private String buildFlashcardsHistoryContent(FlashcardsSessionDto activeSet) {
        StringBuilder builder = new StringBuilder();

        builder.append("Flashcards Review\n");
        builder.append("====================\n\n");

        builder.append("Total cards: ")
                .append(activeSet.getTotalCards())
                .append("\n");

        builder.append("Known cards: ")
                .append(activeSet.getKnownCount())
                .append("\n");

        builder.append("Learning cards: ")
                .append(activeSet.getLearningCount())
                .append("\n");

        builder.append("Language: ")
                .append(activeSet.getLanguage() == null ? "Unknown" : activeSet.getLanguage())
                .append("\n\n");

        builder.append("Cards\n");
        builder.append("--------------------\n\n");

        List<FlashcardDto> cards = activeSet.getCards() == null
                ? new ArrayList<>()
                : activeSet.getCards();

        for (int i = 0; i < cards.size(); i++) {
            FlashcardDto card = cards.get(i);

            builder.append("Card ").append(i + 1).append("\n");

            builder.append("Front: ")
                    .append(card.getFront() == null ? "" : card.getFront())
                    .append("\n");

            builder.append("Back: ")
                    .append(card.getBack() == null ? "" : card.getBack())
                    .append("\n");

            builder.append("Status: ")
                    .append(card.getStatus() == null ? "new" : card.getStatus())
                    .append("\n\n");
        }

        return builder.toString();
    }

    private String buildReviewDetailsJson(FlashcardsSessionDto activeSet) {
        List<Map<String, Object>> details = new ArrayList<>();

        List<FlashcardDto> cards = activeSet.getCards() == null
                ? new ArrayList<>()
                : activeSet.getCards();

        for (FlashcardDto card : cards) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("front", card.getFront());
            item.put("back", card.getBack());
            item.put("status", card.getStatus());

            details.add(item);
        }

        try {
            return objectMapper.writeValueAsString(details);
        } catch (Exception e) {
            return "[]";
        }
    }

    private String extractJsonArray(String raw) {
        if (raw == null) {
            throw new RuntimeException("Empty AI response");
        }

        int start = raw.indexOf("[");
        int end = raw.lastIndexOf("]");

        if (start == -1 || end == -1 || end <= start) {
            throw new RuntimeException("No JSON array found");
        }

        return raw.substring(start, end + 1);
    }
}