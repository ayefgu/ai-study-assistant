package com.example.studyassistant.repository;

import com.example.studyassistant.entity.History;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoryRepository extends JpaRepository<History, Long> {

    List<History> findByUserIdOrderByDateDesc(Long userId);

    List<History> findAllByOrderByDateDesc();

    long countByUserId(Long userId);
}