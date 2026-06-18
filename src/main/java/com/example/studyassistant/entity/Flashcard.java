package com.example.studyassistant.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "flashcards")
public class Flashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(nullable = false)
    private String front;

    @Lob
    @Column(nullable = false)
    private String back;

    @Column(length = 50)
    private String status = "new";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "set_id")
    private FlashcardSet flashcardSet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public Flashcard() {
    }

    public Flashcard(User user, FlashcardSet flashcardSet, String front, String back, String status) {
        this.user = user;
        this.flashcardSet = flashcardSet;
        this.front = front;
        this.back = back;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getFront() {
        return front;
    }

    public String getBack() {
        return back;
    }

    public String getStatus() {
        return status;
    }

    public FlashcardSet getFlashcardSet() {
        return flashcardSet;
    }

    public User getUser() {
        return user;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setFront(String front) {
        this.front = front;
    }

    public void setBack(String back) {
        this.back = back;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setFlashcardSet(FlashcardSet flashcardSet) {
        this.flashcardSet = flashcardSet;
    }

    public void setUser(User user) {
        this.user = user;
    }
}