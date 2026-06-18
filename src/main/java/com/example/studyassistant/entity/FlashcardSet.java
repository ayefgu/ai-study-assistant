package com.example.studyassistant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "flashcard_sets")
public class FlashcardSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    private String sourceText;

    private LocalDateTime date = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "flashcardSet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Flashcard> flashcards = new ArrayList<>();

    public FlashcardSet() {
    }

    public FlashcardSet(User user, String sourceText) {
        this.user = user;
        this.sourceText = sourceText;
        this.date = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getSourceText() {
        return sourceText;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public User getUser() {
        return user;
    }

    public List<Flashcard> getFlashcards() {
        return flashcards;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setFlashcards(List<Flashcard> flashcards) {
        this.flashcards = flashcards;
    }
}