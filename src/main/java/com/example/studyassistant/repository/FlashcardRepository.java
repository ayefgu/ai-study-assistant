package com.example.studyassistant.repository;

import com.example.studyassistant.entity.Flashcard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {
    List<Flashcard> findByUserIdAndFlashcardSetIdOrderByIdAsc(Long userId, Long flashcardSetId);
    long countByUserId(Long userId);
}