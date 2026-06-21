package com.example.studyassistant.service;

import com.example.studyassistant.dto.QuizAttemptSessionDto;
import com.example.studyassistant.dto.QuizQuestionDto;
import com.example.studyassistant.entity.QuizAttemptDetail;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.QuizAttemptDetailRepository;
import com.example.studyassistant.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuizPageService {

    private final OpenAiService openAiService;
    private final UserRepository userRepository;
    private final QuizAttemptDetailRepository quizAttemptDetailRepository;
    private final StudyPageService studyPageService;
    private final HistorySaveService historySaveService;
    private final ObjectMapper objectMapper;

    public QuizPageService(
            OpenAiService openAiService,
            UserRepository userRepository,
            QuizAttemptDetailRepository quizAttemptDetailRepository,
            StudyPageService studyPageService,
            HistorySaveService historySaveService,
            ObjectMapper objectMapper
    ) {
        this.openAiService = openAiService;
        this.userRepository = userRepository;
        this.quizAttemptDetailRepository = quizAttemptDetailRepository;
        this.studyPageService = studyPageService;
        this.historySaveService = historySaveService;
        this.objectMapper = objectMapper;
    }

    public List<QuizQuestionDto> generateQuiz(
            String sourceText,
            int questionCount,
            String difficulty,
            String language
    ) {
        if (sourceText == null || sourceText.isBlank()) {
            throw new RuntimeException("Source text is empty. Upload a valid TXT or PDF file.");
        }

        String safeText = sourceText.trim();

        if (safeText.length() > 12000) {
            safeText = safeText.substring(0, 12000);
        }

        String prompt = """
            You are a quiz generator.

            Your task:
            Create exactly %d multiple choice questions based ONLY on the study material below.

            STRICT RULES:
            - Use ONLY the information from the study material.
            - Do NOT create questions from general knowledge.
            - Do NOT create random questions.
            - Do NOT add facts that are not in the study material.
            - If the material is short, still make questions only from that material.
            - Difficulty: %s
            - Language: %s
            - All questions, options, and explanations must be written in %s.
            - Even if the source text is in another language, output everything in %s.
            - The "answer" must be only one letter: A, B, C, or D.
            - Return ONLY valid JSON.
            - Do NOT use markdown.
            - Do NOT write anything before or after JSON.

            JSON FORMAT:
            [
              {
                "question": "Question based only on the material",
                "options": ["A) option", "B) option", "C) option", "D) option"],
                "answer": "A",
                "explanation": "Short explanation based only on the material"
              }
            ]

            STUDY MATERIAL:
            \"\"\"
            %s
            \"\"\"
            """.formatted(
                questionCount,
                difficulty,
                language,
                language,
                language,
                safeText
        );

        String raw = openAiService.generateText(prompt);

        String json = extractJsonArray(raw);

        try {
            List<QuizQuestionDto> questions = objectMapper.readValue(
                    json,
                    new TypeReference<List<QuizQuestionDto>>() {}
            );

            if (questions == null || questions.isEmpty()) {
                throw new RuntimeException("Quiz data is empty");
            }

            return questions;

        } catch (Exception e) {
            throw new RuntimeException("Quiz format error. AI did not return valid JSON.");
        }
    }

    public QuizAttemptSessionDto checkQuiz(
            QuizAttemptSessionDto activeQuiz,
            Map<Integer, String> selectedAnswers
    ) {
        int score = 0;
        List<QuizQuestionDto> quizData = activeQuiz.getQuizData();

        if (quizData == null) {
            quizData = new ArrayList<>();
        }

        if (selectedAnswers == null) {
            selectedAnswers = new HashMap<>();
        }

        for (int i = 0; i < quizData.size(); i++) {
            QuizQuestionDto question = quizData.get(i);

            String selected = selectedAnswers.get(i);
            String correctLetter = question.getAnswer();

            if (selected != null && correctLetter != null && selected.startsWith(correctLetter)) {
                score++;
            }
        }

        int total = quizData.size();
        int percent = total == 0 ? 0 : (int) Math.round((score * 100.0) / total);

        activeQuiz.setAnswers(selectedAnswers);
        activeQuiz.setScore(score);
        activeQuiz.setTotal(total);
        activeQuiz.setPercent(percent);
        activeQuiz.setChecked(true);
        activeQuiz.setFeedbackMessage(getFeedbackMessage(percent));

        return activeQuiz;
    }

    public void saveQuizAttemptIfUser(Long userId, QuizAttemptSessionDto activeQuiz) {
        if (userId == null) {
            return;
        }

        if (activeQuiz == null) {
            throw new RuntimeException("Quiz session is empty");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String title = studyPageService.generateHistoryTitle(
                activeQuiz.getSourceText(),
                activeQuiz.getLanguage()
        );

        String reviewDetailsJson = buildReviewDetailsJson(activeQuiz);
        String historyContent = buildQuizHistoryContent(activeQuiz);

        historySaveService.saveHistory(
                user,
                "QUIZ",
                title,
                historyContent,
                (double) activeQuiz.getPercent()
        );

        QuizAttemptDetail detail = new QuizAttemptDetail();
        detail.setUser(user);
        detail.setTopicTitle(title);
        detail.setDifficulty(activeQuiz.getDifficulty());
        detail.setLanguage(activeQuiz.getLanguage());
        detail.setScore(activeQuiz.getScore());
        detail.setTotal(activeQuiz.getTotal());
        detail.setPercent((double) activeQuiz.getPercent());
        detail.setDetails(reviewDetailsJson);

        quizAttemptDetailRepository.save(detail);
    }

    private String buildQuizHistoryContent(QuizAttemptSessionDto activeQuiz) {
        StringBuilder builder = new StringBuilder();

        builder.append("Quiz Result\n");
        builder.append("====================\n\n");

        builder.append("Score: ")
                .append(activeQuiz.getScore())
                .append("/")
                .append(activeQuiz.getTotal())
                .append(" (")
                .append(activeQuiz.getPercent())
                .append("%)")
                .append("\n");

        builder.append("Difficulty: ")
                .append(activeQuiz.getDifficulty() == null ? "Unknown" : activeQuiz.getDifficulty())
                .append("\n");

        builder.append("Language: ")
                .append(activeQuiz.getLanguage() == null ? "Unknown" : activeQuiz.getLanguage())
                .append("\n\n");

        builder.append("Questions Review\n");
        builder.append("--------------------\n\n");

        List<QuizQuestionDto> quizData = activeQuiz.getQuizData() == null
                ? new ArrayList<>()
                : activeQuiz.getQuizData();

        Map<Integer, String> answers = activeQuiz.getAnswers() == null
                ? new HashMap<>()
                : activeQuiz.getAnswers();

        for (int i = 0; i < quizData.size(); i++) {
            QuizQuestionDto q = quizData.get(i);

            String selected = answers.get(i);
            String correctLetter = q.getAnswer();
            String correctOption = findCorrectOption(q, correctLetter);
            boolean isCorrect = selected != null && correctLetter != null && selected.startsWith(correctLetter);

            builder.append("Q").append(i + 1).append(". ")
                    .append(q.getQuestion() == null ? "" : q.getQuestion())
                    .append("\n");

            if (q.getOptions() != null) {
                for (String option : q.getOptions()) {
                    builder.append(option).append("\n");
                }
            }

            builder.append("Selected answer: ")
                    .append(selected == null ? "No answer" : selected)
                    .append("\n");

            builder.append("Correct answer: ")
                    .append(correctOption.isBlank() ? correctLetter : correctOption)
                    .append("\n");

            builder.append("Result: ")
                    .append(isCorrect ? "Correct" : "Wrong")
                    .append("\n");

            builder.append("Explanation: ")
                    .append(q.getExplanation() == null ? "" : q.getExplanation())
                    .append("\n\n");
        }

        return builder.toString();
    }

    private String buildReviewDetailsJson(QuizAttemptSessionDto activeQuiz) {
        List<Map<String, Object>> details = new ArrayList<>();

        List<QuizQuestionDto> quizData = activeQuiz.getQuizData() == null
                ? new ArrayList<>()
                : activeQuiz.getQuizData();

        Map<Integer, String> answers = activeQuiz.getAnswers() == null
                ? new HashMap<>()
                : activeQuiz.getAnswers();

        for (int i = 0; i < quizData.size(); i++) {
            QuizQuestionDto q = quizData.get(i);

            String selected = answers.get(i);
            String correctLetter = q.getAnswer();
            String correctOption = findCorrectOption(q, correctLetter);
            boolean isCorrect = selected != null && correctLetter != null && selected.startsWith(correctLetter);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("question", q.getQuestion());
            item.put("options", q.getOptions());
            item.put("selected_answer", selected);
            item.put("correct_answer", correctOption);
            item.put("is_correct", isCorrect);
            item.put("explanation", q.getExplanation());

            details.add(item);
        }

        try {
            return objectMapper.writeValueAsString(details);
        } catch (Exception e) {
            return "[]";
        }
    }

    private String findCorrectOption(QuizQuestionDto question, String correctLetter) {
        if (question == null || question.getOptions() == null || correctLetter == null) {
            return "";
        }

        for (String option : question.getOptions()) {
            if (option != null && option.startsWith(correctLetter)) {
                return option;
            }
        }

        return correctLetter;
    }

    private String extractJsonArray(String raw) {
        if (raw == null) {
            throw new RuntimeException("Empty AI response");
        }

        int start = raw.indexOf("[");
        int end = raw.lastIndexOf("]");

        if (start == -1 || end == -1 || end <= start) {
            throw new RuntimeException("No JSON array found");
        }

        return raw.substring(start, end + 1);
    }

    private String getFeedbackMessage(int percent) {
        if (percent >= 90) {
            return "🔥 Excellent work! You understood the material very well.";
        } else if (percent >= 70) {
            return "✅ Good job! You understand most of the material.";
        } else if (percent >= 50) {
            return "🙂 Not bad, but you should review some parts again.";
        } else {
            return "📚 You need more review. Try studying the material again.";
        }
    }
}