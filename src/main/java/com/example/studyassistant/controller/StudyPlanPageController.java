package com.example.studyassistant.controller;

import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.StudyPlanPageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/study-plan")
public class StudyPlanPageController {

    private final StudyPlanPageService studyPlanPageService;

    public StudyPlanPageController(StudyPlanPageService studyPlanPageService) {
        this.studyPlanPageService = studyPlanPageService;
    }

    @GetMapping
    public String studyPlanPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isAdmin()) {
            return "redirect:/admin";
        }

        if (user.isGuest()) {
            model.addAttribute("user", user);
            model.addAttribute("guestMessage", "Study Plan is not available for guests.");
            return "study-plan";
        }

        model.addAttribute("user", user);
        model.addAttribute("plans", studyPlanPageService.getPlans(user.getId()));

        return "study-plan";
    }

    @PostMapping("/create")
    public String createPlan(
            @RequestParam("topic") String topic,
            @RequestParam("goal") String goal,
            @RequestParam("durationWeeks") Integer durationWeeks,
            @RequestParam("sessionsPerWeek") Integer sessionsPerWeek,
            @RequestParam("hoursPerDay") Double hoursPerDay,
            @RequestParam("language") String language,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isGuest()) {
            redirectAttributes.addFlashAttribute("error", "Study Plan is not available for guests.");
            return "redirect:/study-plan";
        }

        try {
            studyPlanPageService.createPlan(
                    user.getId(),
                    topic,
                    goal,
                    durationWeeks,
                    sessionsPerWeek,
                    hoursPerDay,
                    language
            );

            redirectAttributes.addFlashAttribute("success", "Study plan created!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create study plan: " + e.getMessage());
        }

        return "redirect:/study-plan";
    }

    @PostMapping("/task/{id}/complete")
    public String completeTask(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            studyPlanPageService.completeTask(id, user.getId());
            redirectAttributes.addFlashAttribute("success", "Task completed!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/study-plan";
    }

    @PostMapping("/task/{id}/reopen")
    public String reopenTask(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            studyPlanPageService.reopenTask(id, user.getId());
            redirectAttributes.addFlashAttribute("success", "Task reopened!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/study-plan";
    }

    @PostMapping("/delete/{id}")
    public String deletePlan(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            studyPlanPageService.deletePlan(id, user.getId());
            redirectAttributes.addFlashAttribute("success", "Study plan deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/study-plan";
    }

    @PostMapping("/task/{id}/study")
    public String prepareStudyMaterial(
            @PathVariable Long id,
            @RequestParam(value = "language", defaultValue = "English") String language,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            String material = studyPlanPageService.prepareTaskMaterial(
                    id,
                    user.getId(),
                    "study",
                    language
            );

            session.setAttribute("lastUploadedText", material);
            session.setAttribute("lastUploadedFilename", "Study Plan Task Material");
            session.setAttribute("lastResult", material);
            session.setAttribute("studyLanguage", language);
            session.setAttribute("studyMode", "explain");

            redirectAttributes.addFlashAttribute("success", "Study material prepared from your task!");

            return "redirect:/study";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/study-plan";
        }
    }

    @PostMapping("/task/{id}/flashcards")
    public String prepareFlashcardsMaterial(
            @PathVariable Long id,
            @RequestParam(value = "language", defaultValue = "English") String language,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            String material = studyPlanPageService.prepareTaskMaterial(
                    id,
                    user.getId(),
                    "flashcards",
                    language
            );

            session.setAttribute("lastUploadedText", material);
            session.setAttribute("lastUploadedFilename", "Flashcards Material From Study Plan");
            session.setAttribute("flashcardsLanguage", language);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Flashcards material prepared. Now choose 'Use last uploaded Study material'."
            );

            return "redirect:/flashcards";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/study-plan";
        }
    }

    @PostMapping("/task/{id}/quiz")
    public String prepareQuizMaterial(
            @PathVariable Long id,
            @RequestParam(value = "language", defaultValue = "English") String language,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            String material = studyPlanPageService.prepareTaskMaterial(
                    id,
                    user.getId(),
                    "quiz",
                    language
            );

            session.setAttribute("lastUploadedText", material);
            session.setAttribute("lastUploadedFilename", "Quiz Material From Study Plan");
            session.setAttribute("quizLanguage", language);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Quiz material prepared. Now choose 'Use last uploaded Study material'."
            );

            return "redirect:/quiz";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/study-plan";
        }
    }
}