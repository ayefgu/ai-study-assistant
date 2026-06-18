package com.example.studyassistant.service;

import com.example.studyassistant.dto.StudyPlanViewDto;
import com.example.studyassistant.dto.StudyTaskDto;
import com.example.studyassistant.entity.StudyPlan;
import com.example.studyassistant.entity.StudyTask;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.StudyPlanRepository;
import com.example.studyassistant.repository.StudyTaskRepository;
import com.example.studyassistant.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class StudyPlanPageService {

    private final OpenAiService openAiService;
    private final UserRepository userRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final StudyTaskRepository studyTaskRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public StudyPlanPageService(
            OpenAiService openAiService,
            UserRepository userRepository,
            StudyPlanRepository studyPlanRepository,
            StudyTaskRepository studyTaskRepository
    ) {
        this.openAiService = openAiService;
        this.userRepository = userRepository;
        this.studyPlanRepository = studyPlanRepository;
        this.studyTaskRepository = studyTaskRepository;
    }

    public List<StudyPlanViewDto> getPlans(Long userId) {
        return studyPlanRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toViewDto)
                .toList();
    }

    public StudyPlanViewDto createPlan(
            Long userId,
            String topic,
            String goal,
            Integer durationWeeks,
            Integer sessionsPerWeek,
            Double hoursPerDay,
            String language
    ) {
        if (topic == null || topic.isBlank()) {
            throw new RuntimeException("Topic is required");
        }

        if (goal == null || goal.isBlank()) {
            throw new RuntimeException("Goal is required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudyPlan plan = new StudyPlan();
        plan.setUser(user);
        plan.setTopic(topic);
        plan.setGoal(goal);
        plan.setDurationWeeks(durationWeeks);
        plan.setSessionsPerWeek(sessionsPerWeek);
        plan.setHoursPerDay(hoursPerDay);
        plan.setProgress(0.0);
        plan.setStatus("active");

        StudyPlan savedPlan = studyPlanRepository.save(plan);

        String aiPlanText = generateAiPlanText(topic, goal, durationWeeks, sessionsPerWeek, hoursPerDay, language);

        createTasksFromAiText(savedPlan, aiPlanText, durationWeeks, sessionsPerWeek);

        updateProgress(savedPlan.getId());

        return toViewDto(savedPlan);
    }

    public void completeTask(Long taskId, Long userId) {
        StudyTask task = studyTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        StudyPlan plan = task.getStudyPlan();

        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        task.setCompleted(true);
        task.setCompletionDate(LocalDateTime.now());
        studyTaskRepository.save(task);

        updateProgress(plan.getId());
    }

    public void reopenTask(Long taskId, Long userId) {
        StudyTask task = studyTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        StudyPlan plan = task.getStudyPlan();

        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        task.setCompleted(false);
        task.setCompletionDate(null);
        studyTaskRepository.save(task);

        updateProgress(plan.getId());
    }

    public void deletePlan(Long planId, Long userId) {
        StudyPlan plan = studyPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));

        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        studyPlanRepository.delete(plan);
    }

    public String prepareTaskMaterial(Long taskId, Long userId, String mode, String language) {
        StudyTask task = studyTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        StudyPlan plan = task.getStudyPlan();

        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        String prompt;

        if ("flashcards".equalsIgnoreCase(mode)) {
            prompt = """
                Create study material for flashcards based on this learning task.

                Topic: %s
                Goal: %s
                Task title: %s
                Task description: %s

                Write in %s.

                Requirements:
                - Focus on key terms, new words, definitions, and short explanations.
                - Make the material suitable for flashcards.
                - Include vocabulary or concepts that the student should memorize.
                - Do not create flashcards JSON.
                - Write normal study notes only.
                """.formatted(
                    plan.getTopic(),
                    plan.getGoal(),
                    task.getTitle(),
                    task.getDescription(),
                    language
            );

        } else if ("quiz".equalsIgnoreCase(mode)) {
            prompt = """
                Create study material for quiz practice based on this learning task.

                Topic: %s
                Goal: %s
                Task title: %s
                Task description: %s

                Write in %s.

                Requirements:
                - Explain the important facts clearly.
                - Include details that can be tested in multiple-choice questions.
                - Include examples.
                - Make the content suitable for quiz generation.
                - Do not create quiz questions yet.
                - Write normal study notes only.
                """.formatted(
                    plan.getTopic(),
                    plan.getGoal(),
                    task.getTitle(),
                    task.getDescription(),
                    language
            );

        } else {
            prompt = """
                Create a complete study lesson based on this learning task.

                Topic: %s
                Goal: %s
                Task title: %s
                Task description: %s

                Write in %s.

                Requirements:
                - Explain the topic clearly for a beginner student.
                - Include key points.
                - Include examples.
                - Include what the student should memorize.
                - Include a short checklist at the end.
                - Make it practical and easy to study.
                """.formatted(
                    plan.getTopic(),
                    plan.getGoal(),
                    task.getTitle(),
                    task.getDescription(),
                    language
            );
        }

        return openAiService.generateText(prompt);
    }

    private String generateAiPlanText(
            String topic,
            String goal,
            Integer durationWeeks,
            Integer sessionsPerWeek,
            Double hoursPerDay,
            String language
    ) {
        String prompt = """
                Create a practical study plan.

                Topic: %s
                Goal: %s
                Duration: %d weeks
                Sessions per week: %d
                Hours per session: %.1f
                Language: %s

                STRICT FORMAT:
                Write exactly %d lines.
                Each line must follow this format:
                Week X Day Y: Task title - Task description

                Rules:
                - Write in %s.
                - Keep tasks realistic.
                - Do not use markdown tables.
                - Do not add extra text before or after the plan.
                """.formatted(
                topic,
                goal,
                durationWeeks,
                sessionsPerWeek,
                hoursPerDay,
                language,
                durationWeeks * sessionsPerWeek,
                language
        );

        return openAiService.generateText(prompt);
    }

    private void createTasksFromAiText(
            StudyPlan plan,
            String aiPlanText,
            Integer durationWeeks,
            Integer sessionsPerWeek
    ) {
        String[] lines = aiPlanText == null ? new String[0] : aiPlanText.split("\\R");

        int created = 0;
        int totalNeeded = durationWeeks * sessionsPerWeek;

        for (String line : lines) {
            if (created >= totalNeeded) {
                break;
            }

            if (line == null || line.isBlank()) {
                continue;
            }

            int week = created / sessionsPerWeek + 1;
            int day = created % sessionsPerWeek + 1;

            String cleaned = line.trim()
                    .replaceFirst("^[-*]\\s*", "")
                    .replaceFirst("^\\d+[.)]\\s*", "");

            String title = cleaned;
            String description = "Study session for " + plan.getTopic();

            if (cleaned.contains(":")) {
                cleaned = cleaned.substring(cleaned.indexOf(":") + 1).trim();
            }

            if (cleaned.contains(" - ")) {
                String[] parts = cleaned.split(" - ", 2);
                title = parts[0].trim();
                description = parts[1].trim();
            } else {
                title = cleaned;
            }

            saveTask(plan, week, day, title, description);
            created++;
        }

        while (created < totalNeeded) {
            int week = created / sessionsPerWeek + 1;
            int day = created % sessionsPerWeek + 1;

            saveTask(
                    plan,
                    week,
                    day,
                    "Study " + plan.getTopic(),
                    "Work on: " + plan.getGoal()
            );

            created++;
        }
    }

    private void saveTask(
            StudyPlan plan,
            Integer week,
            Integer day,
            String title,
            String description
    ) {
        StudyTask task = new StudyTask();
        task.setStudyPlan(plan);
        task.setWeekNumber(week);
        task.setDayNumber(day);
        task.setTitle(title);
        task.setDescription(description);
        task.setCompleted(false);
        task.setReviewRequired(false);

        studyTaskRepository.save(task);
    }

    private void updateProgress(Long planId) {
        StudyPlan plan = studyPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));

        List<StudyTask> tasks = studyTaskRepository.findByStudyPlanIdOrderByWeekNumberAscDayNumberAsc(plan.getId());

        if (tasks.isEmpty()) {
            plan.setProgress(0.0);
            plan.setStatus("active");
            studyPlanRepository.save(plan);
            return;
        }

        long completed = tasks.stream()
                .filter(task -> Boolean.TRUE.equals(task.getCompleted()))
                .count();

        double progress = Math.round((completed * 100.0) / tasks.size());

        plan.setProgress(progress);

        if (progress >= 100) {
            plan.setStatus("completed");
        } else {
            plan.setStatus("active");
        }

        studyPlanRepository.save(plan);
    }

    private StudyPlanViewDto toViewDto(StudyPlan plan) {
        List<StudyTaskDto> tasks = studyTaskRepository.findByStudyPlanIdOrderByWeekNumberAscDayNumberAsc(plan.getId())
                .stream()
                .map(task -> new StudyTaskDto(
                        task.getId(),
                        task.getWeekNumber(),
                        task.getDayNumber(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getCompleted()
                ))
                .toList();

        return new StudyPlanViewDto(
                plan.getId(),
                plan.getTopic(),
                plan.getGoal(),
                plan.getDurationWeeks(),
                plan.getSessionsPerWeek(),
                plan.getHoursPerDay(),
                plan.getProgress(),
                plan.getStatus(),
                plan.getCreatedAt() == null ? "" : plan.getCreatedAt().format(formatter),
                tasks
        );
    }
}