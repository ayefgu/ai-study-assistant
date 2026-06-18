package com.example.studyassistant.repository;

import com.example.studyassistant.entity.LessonReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonReviewRepository extends JpaRepository<LessonReview, Long> {
    List<LessonReview> findByUserIdOrderByCreatedAtDesc(Long userId);
}