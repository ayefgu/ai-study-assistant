package com.example.studyassistant.controller;

import com.example.studyassistant.dto.ChatMessageDto;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.FileTextExtractorService;
import com.example.studyassistant.service.HistoryService;
import com.example.studyassistant.service.StudyPageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/study")
public class StudyPageController {

    private final FileTextExtractorService fileTextExtractorService;
    private final StudyPageService studyPageService;
    private final HistoryService historyService;

    public StudyPageController(
            FileTextExtractorService fileTextExtractorService,
            StudyPageService studyPageService,
            HistoryService historyService
    ) {
        this.fileTextExtractorService = fileTextExtractorService;
        this.studyPageService = studyPageService;
        this.historyService = historyService;
    }

    @GetMapping
    public String studyPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isAdmin()) {
            return "redirect:/admin";
        }

        model.addAttribute("user", user);
        model.addAttribute("selectedLanguage", getStringSession(session, "studyLanguage", "English"));
        model.addAttribute("selectedMode", getStringSession(session, "studyMode", "Translate"));
        model.addAttribute("lastUploadedText", getStringSession(session, "lastUploadedText", ""));
        model.addAttribute("lastUploadedFilename", getStringSession(session, "lastUploadedFilename", ""));
        model.addAttribute("lastResult", getStringSession(session, "lastResult", ""));
        model.addAttribute("chatHistory", getChatHistory(session));

        return "study";
    }

    @PostMapping("/generate")
    public String generate(
            @RequestParam("file") MultipartFile file,
            @RequestParam("language") String language,
            @RequestParam("mode") String mode,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            String text = fileTextExtractorService.extractText(file);

            if (text == null || text.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "The file is empty or text could not be extracted");
                return "redirect:/study";
            }

            String normalizedMode = studyPageService.normalizeMode(mode);
            String result = studyPageService.generateStudyResponse(text, normalizedMode, language);

            session.setAttribute("lastUploadedText", text);
            session.setAttribute("lastUploadedFilename", file.getOriginalFilename());
            session.setAttribute("lastResult", result);
            session.setAttribute("studyLanguage", language);
            session.setAttribute("studyMode", mode);
            session.setAttribute("chatHistory", new ArrayList<ChatMessageDto>());

            if (!user.isGuest()) {
                String title = studyPageService.generateHistoryTitle(text, language);
                historyService.saveHistory(
                        user.getId(),
                        normalizedMode,
                        result,
                        null,
                        title
                );
            }

            redirectAttributes.addFlashAttribute("success", "Result generated successfully");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "AI response error: " + e.getMessage());
        }

        return "redirect:/study";
    }

    @PostMapping("/chat")
    public String chat(
            @RequestParam("question") String question,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        String material = getStringSession(session, "lastUploadedText", "");
        String language = getStringSession(session, "studyLanguage", "English");

        if (material.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Upload and generate study material first");
            return "redirect:/study";
        }

        if (question == null || question.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Write a question first");
            return "redirect:/study";
        }

        try {
            List<ChatMessageDto> chatHistory = getChatHistory(session);

            chatHistory.add(new ChatMessageDto("user", question));

            String answer = studyPageService.chatAboutMaterial(material, question, language);

            chatHistory.add(new ChatMessageDto("assistant", answer));

            session.setAttribute("chatHistory", chatHistory);

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Chat error: " + e.getMessage());
        }

        return "redirect:/study";
    }

    @PostMapping("/reset")
    public String reset(HttpSession session) {
        session.removeAttribute("lastUploadedText");
        session.removeAttribute("lastUploadedFilename");
        session.removeAttribute("lastResult");
        session.removeAttribute("chatHistory");

        return "redirect:/study";
    }

    private String getStringSession(HttpSession session, String key, String defaultValue) {
        Object value = session.getAttribute(key);
        return value == null ? defaultValue : value.toString();
    }

    @SuppressWarnings("unchecked")
    private List<ChatMessageDto> getChatHistory(HttpSession session) {
        Object value = session.getAttribute("chatHistory");

        if (value instanceof List<?>) {
            return (List<ChatMessageDto>) value;
        }

        return new ArrayList<>();
    }
}