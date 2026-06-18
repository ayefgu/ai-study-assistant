package com.example.studyassistant.repository;

import com.example.studyassistant.entity.FlashcardsAttemptDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlashcardsAttemptDetailRepository extends JpaRepository<FlashcardsAttemptDetail, Long> {
    List<FlashcardsAttemptDetail> findByUserIdOrderByDateDesc(Long userId);
}