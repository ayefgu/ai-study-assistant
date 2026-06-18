package com.example.studyassistant.repository;

import com.example.studyassistant.entity.QuizAttemptDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuizAttemptDetailRepository extends JpaRepository<QuizAttemptDetail, Long> {

    List<QuizAttemptDetail> findByUserIdOrderByDateDesc(Long userId);

    long countByUserId(Long userId);

    @Query("select coalesce(avg(q.percent), 0) from QuizAttemptDetail q")
    Double getAverageQuizScore();
}