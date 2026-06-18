package com.example.studyassistant.controller;

import com.example.studyassistant.dto.QuizAttemptSessionDto;
import com.example.studyassistant.dto.QuizQuestionDto;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.FileTextExtractorService;
import com.example.studyassistant.service.QuizPageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/quiz")
public class QuizPageController {

    private final FileTextExtractorService fileTextExtractorService;
    private final QuizPageService quizPageService;

    public QuizPageController(
            FileTextExtractorService fileTextExtractorService,
            QuizPageService quizPageService
    ) {
        this.fileTextExtractorService = fileTextExtractorService;
        this.quizPageService = quizPageService;
    }

    @GetMapping
    public String quizPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isAdmin()) {
            return "redirect:/admin";
        }

        model.addAttribute("user", user);
        model.addAttribute("selectedLanguage", getStringSession(session, "quizLanguage", "English"));
        model.addAttribute("selectedDifficulty", getStringSession(session, "quizDifficulty", "Easy"));
        model.addAttribute("questionCount", getIntSession(session, "quizQuestionCount", 5));
        model.addAttribute("hasStudyMaterial", !getStringSession(session, "lastUploadedText", "").isBlank());
        model.addAttribute("activeQuiz", getActiveQuiz(session));

        return "quiz";
    }

    @PostMapping("/generate")
    public String generateQuiz(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("language") String language,
            @RequestParam("difficulty") String difficulty,
            @RequestParam("questionCount") int questionCount,
            @RequestParam(value = "useStudyMaterial", required = false) String useStudyMaterial,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            String sourceText;

            if ("yes".equals(useStudyMaterial)) {
                sourceText = getStringSession(session, "lastUploadedText", "");

                if (sourceText.isBlank()) {
                    redirectAttributes.addFlashAttribute("error", "No study material found. Upload a file first.");
                    return "redirect:/quiz";
                }

            } else {
                sourceText = fileTextExtractorService.extractText(file);
            }

            if (sourceText == null || sourceText.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "No study material found");
                return "redirect:/quiz";
            }

            List<QuizQuestionDto> questions = quizPageService.generateQuiz(
                    sourceText,
                    questionCount,
                    difficulty,
                    language
            );

            QuizAttemptSessionDto activeQuiz = new QuizAttemptSessionDto(
                    questions,
                    difficulty,
                    language,
                    sourceText
            );

            session.setAttribute("activeQuiz", activeQuiz);
            session.setAttribute("quizLanguage", language);
            session.setAttribute("quizDifficulty", difficulty);
            session.setAttribute("quizQuestionCount", questionCount);

            redirectAttributes.addFlashAttribute("success", "Quiz generated successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to generate quiz: " + e.getMessage());
        }

        return "redirect:/quiz";
    }

    @PostMapping("/check")
    public String checkQuiz(
            @RequestParam Map<String, String> params,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        QuizAttemptSessionDto activeQuiz = getActiveQuiz(session);

        if (activeQuiz == null || activeQuiz.getQuizData() == null || activeQuiz.getQuizData().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Generate quiz first");
            return "redirect:/quiz";
        }

        Map<Integer, String> selectedAnswers = new HashMap<>();

        for (int i = 0; i < activeQuiz.getQuizData().size(); i++) {
            String selected = params.get("answer_" + i);

            if (selected != null && !selected.isBlank()) {
                selectedAnswers.put(i, selected);
            }
        }

        QuizAttemptSessionDto checkedQuiz = quizPageService.checkQuiz(activeQuiz, selectedAnswers);
        session.setAttribute("activeQuiz", checkedQuiz);

        if (!user.isGuest()) {
            quizPageService.saveQuizAttemptIfUser(user.getId(), checkedQuiz);
        }

        redirectAttributes.addFlashAttribute("success", "Quiz checked!");

        return "redirect:/quiz";
    }

    @PostMapping("/reset")
    public String resetQuiz(HttpSession session) {
        session.removeAttribute("activeQuiz");
        return "redirect:/quiz";
    }

    private String getStringSession(HttpSession session, String key, String defaultValue) {
        Object value = session.getAttribute(key);
        return value == null ? defaultValue : value.toString();
    }

    private int getIntSession(HttpSession session, String key, int defaultValue) {
        Object value = session.getAttribute(key);

        if (value instanceof Integer integer) {
            return integer;
        }

        return defaultValue;
    }

    private QuizAttemptSessionDto getActiveQuiz(HttpSession session) {
        Object value = session.getAttribute("activeQuiz");

        if (value instanceof QuizAttemptSessionDto quiz) {
            return quiz;
        }

        return null;
    }
}