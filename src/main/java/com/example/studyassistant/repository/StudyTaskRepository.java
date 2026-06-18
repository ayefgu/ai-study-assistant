package com.example.studyassistant.repository;

import com.example.studyassistant.entity.StudyTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {
    List<StudyTask> findByStudyPlanIdOrderByWeekNumberAscDayNumberAsc(Long planId);
}