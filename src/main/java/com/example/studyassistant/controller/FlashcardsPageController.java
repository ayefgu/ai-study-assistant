package com.example.studyassistant.controller;

import com.example.studyassistant.dto.FlashcardsSessionDto;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.FileTextExtractorService;
import com.example.studyassistant.service.FlashcardsPageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/flashcards")
public class FlashcardsPageController {

    private final FileTextExtractorService fileTextExtractorService;
    private final FlashcardsPageService flashcardsPageService;

    public FlashcardsPageController(
            FileTextExtractorService fileTextExtractorService,
            FlashcardsPageService flashcardsPageService
    ) {
        this.fileTextExtractorService = fileTextExtractorService;
        this.flashcardsPageService = flashcardsPageService;
    }

    @GetMapping
    public String flashcardsPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isAdmin()) {
            return "redirect:/admin";
        }

        if (user.isGuest()) {
            model.addAttribute("user", user);
            model.addAttribute("guestMessage", "Flashcards are not available for guests.");
            return "flashcards";
        }

        FlashcardsSessionDto activeSet = getActiveFlashcards(session);

        if (activeSet != null && activeSet.isFinished() && !activeSet.isSavedToDb()) {
            flashcardsPageService.saveFinishedAttemptIfNeeded(user.getId(), activeSet);
            session.setAttribute("activeFlashcards", activeSet);
        }

        model.addAttribute("user", user);
        model.addAttribute("selectedLanguage", getStringSession(session, "flashcardsLanguage", "English"));
        model.addAttribute("cardCount", getIntSession(session, "flashcardsCount", 5));
        model.addAttribute("hasStudyMaterial", !getStringSession(session, "lastUploadedText", "").isBlank());
        model.addAttribute("activeSet", activeSet);

        return "flashcards";
    }

    @PostMapping("/generate")
    public String generateFlashcards(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("language") String language,
            @RequestParam("cardCount") int cardCount,
            @RequestParam(value = "useStudyMaterial", required = false) String useStudyMaterial,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isGuest()) {
            redirectAttributes.addFlashAttribute("error", "Flashcards are not available for guests.");
            return "redirect:/flashcards";
        }

        try {
            String sourceText;

            if ("yes".equals(useStudyMaterial)) {
                sourceText = getStringSession(session, "lastUploadedText", "");

                if (sourceText.isBlank()) {
                    redirectAttributes.addFlashAttribute("error", "No study material found. Upload a file first.");
                    return "redirect:/flashcards";
                }

            } else {
                sourceText = fileTextExtractorService.extractText(file);
            }

            FlashcardsSessionDto activeSet = flashcardsPageService.generateFlashcards(
                    user.getId(),
                    sourceText,
                    cardCount,
                    language
            );

            session.setAttribute("activeFlashcards", activeSet);
            session.setAttribute("flashcardsLanguage", language);
            session.setAttribute("flashcardsCount", cardCount);

            redirectAttributes.addFlashAttribute("success", "Flashcards created!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to generate flashcards: " + e.getMessage());
        }

        return "redirect:/flashcards";
    }


    @PostMapping("/mark")
    public String markCard(
            @RequestParam("status") String status,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        FlashcardsSessionDto activeSet = getActiveFlashcards(session);

        if (activeSet == null) {
            redirectAttributes.addFlashAttribute("error", "Generate flashcards first");
            return "redirect:/flashcards";
        }

        try {
            activeSet = flashcardsPageService.markCurrentCard(activeSet, user.getId(), status);

            if (activeSet.isFinished()) {
                flashcardsPageService.saveFinishedAttemptIfNeeded(user.getId(), activeSet);
                redirectAttributes.addFlashAttribute("success", "Flashcards finished!");
            }

            session.setAttribute("activeFlashcards", activeSet);

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/flashcards";
    }

    @PostMapping("/reset")
    public String resetFlashcards(HttpSession session) {
        session.removeAttribute("activeFlashcards");
        return "redirect:/flashcards";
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

    private FlashcardsSessionDto getActiveFlashcards(HttpSession session) {
        Object value = session.getAttribute("activeFlashcards");

        if (value instanceof FlashcardsSessionDto flashcardsSessionDto) {
            return flashcardsSessionDto;
        }

        return null;
    }
}