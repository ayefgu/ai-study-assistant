package com.example.studyassistant.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FlashcardsSessionDto implements Serializable {

    private Long setId;
    private List<FlashcardDto> cards = new ArrayList<>();
    private int index = 0;
    private boolean showBack = false;
    private boolean finished = false;
    private boolean savedToDb = false;

    private String sourceText;
    private String language;

    public FlashcardsSessionDto() {
    }

    public FlashcardsSessionDto(Long setId, List<FlashcardDto> cards, String sourceText, String language) {
        this.setId = setId;
        this.cards = cards;
        this.sourceText = sourceText;
        this.language = language;
    }

    public Long getSetId() {
        return setId;
    }

    public List<FlashcardDto> getCards() {
        return cards;
    }

    public int getIndex() {
        return index;
    }

    public boolean isShowBack() {
        return showBack;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isSavedToDb() {
        return savedToDb;
    }

    public String getSourceText() {
        return sourceText;
    }

    public String getLanguage() {
        return language;
    }

    public FlashcardDto getCurrentCard() {
        if (cards == null || cards.isEmpty()) {
            return null;
        }

        if (index < 0 || index >= cards.size()) {
            return null;
        }

        return cards.get(index);
    }

    public int getTotalCards() {
        return cards == null ? 0 : cards.size();
    }

    public int getKnownCount() {
        if (cards == null) {
            return 0;
        }

        return (int) cards.stream()
                .filter(card -> "known".equalsIgnoreCase(card.getStatus()))
                .count();
    }

    public int getLearningCount() {
        if (cards == null) {
            return 0;
        }

        return (int) cards.stream()
                .filter(card -> "learning".equalsIgnoreCase(card.getStatus()))
                .count();
    }

    public void setSetId(Long setId) {
        this.setId = setId;
    }

    public void setCards(List<FlashcardDto> cards) {
        this.cards = cards;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setShowBack(boolean showBack) {
        this.showBack = showBack;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public void setSavedToDb(boolean savedToDb) {
        this.savedToDb = savedToDb;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}