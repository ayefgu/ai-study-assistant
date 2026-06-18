package com.example.studyassistant.repository;

import com.example.studyassistant.entity.FlashcardSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlashcardSetRepository extends JpaRepository<FlashcardSet, Long> {
    List<FlashcardSet> findByUserIdOrderByDateDesc(Long userId);
    long countByUserId(Long userId);
}