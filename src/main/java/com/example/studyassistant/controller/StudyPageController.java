package com.example.studyassistant.controller;

import com.example.studyassistant.dto.ChatMessageDto;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.UserRepository;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.FileTextExtractorService;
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
    private final UserRepository userRepository;

    public StudyPageController(
            FileTextExtractorService fileTextExtractorService,
            StudyPageService studyPageService,
            UserRepository userRepository
    ) {
        this.fileTextExtractorService = fileTextExtractorService;
        this.studyPageService = studyPageService;
        this.userRepository = userRepository;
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

    @PostMapping("/topic")
    public String generateByTopic(
            @RequestParam(value = "topic", required = false) String topic,
            @RequestParam(value = "language", required = false, defaultValue = "English") String language,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto loginUser = SessionUtil.getLoginUser(session);

        if (loginUser == null) {
            return "redirect:/login";
        }

        if (loginUser.isAdmin()) {
            return "redirect:/admin";
        }

        if (topic == null || topic.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Write a study topic first");
            return "redirect:/study";
        }

        try {
            User dbUser = getDbUserIfNotGuest(loginUser);

            String result = studyPageService.generateStudyByTopic(
                    dbUser,
                    topic,
                    language
            );

            session.setAttribute("lastUploadedText", result);
            session.setAttribute("lastUploadedFilename", "Topic: " + topic);
            session.setAttribute("lastResult", result);
            session.setAttribute("studyLanguage", language);
            session.setAttribute("studyMode", "topic");
            session.setAttribute("chatHistory", new ArrayList<ChatMessageDto>());

            redirectAttributes.addFlashAttribute("success", "Study material generated from topic!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "AI topic study error: " + e.getMessage());
        }

        return "redirect:/study";
    }

    @PostMapping("/generate")
    public String generateByFile(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "language", required = false, defaultValue = "English") String language,
            @RequestParam(value = "mode", required = false, defaultValue = "explanation") String mode,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto loginUser = SessionUtil.getLoginUser(session);

        if (loginUser == null) {
            return "redirect:/login";
        }

        if (loginUser.isAdmin()) {
            return "redirect:/admin";
        }

        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Choose a TXT or PDF file first");
            return "redirect:/study";
        }

        try {
            String text = fileTextExtractorService.extractText(file);

            if (text == null || text.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "The file is empty or text could not be extracted");
                return "redirect:/study";
            }

            String normalizedMode = studyPageService.normalizeMode(mode);
            User dbUser = getDbUserIfNotGuest(loginUser);

            String result = studyPageService.generateStudyResponse(
                    dbUser,
                    text,
                    normalizedMode,
                    language
            );

            session.setAttribute("lastUploadedText", text);
            session.setAttribute("lastUploadedFilename", file.getOriginalFilename());
            session.setAttribute("lastResult", result);
            session.setAttribute("studyLanguage", language);
            session.setAttribute("studyMode", mode);
            session.setAttribute("chatHistory", new ArrayList<ChatMessageDto>());

            redirectAttributes.addFlashAttribute("success", "Result generated successfully");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "AI response error: " + e.getMessage());
        }

        return "redirect:/study";
    }

    @PostMapping("/chat")
    public String chat(
            @RequestParam(value = "question", required = false) String question,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto loginUser = SessionUtil.getLoginUser(session);

        if (loginUser == null) {
            return "redirect:/login";
        }

        if (loginUser.isAdmin()) {
            return "redirect:/admin";
        }

        String material = getStringSession(session, "lastUploadedText", "");
        String language = getStringSession(session, "studyLanguage", "English");

        if (material.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Generate study material first");
            return "redirect:/study";
        }

        if (question == null || question.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Write a question first");
            return "redirect:/study";
        }

        try {
            List<ChatMessageDto> chatHistory = getChatHistory(session);

            chatHistory.add(new ChatMessageDto("user", question));

            User dbUser = getDbUserIfNotGuest(loginUser);

            String answer = studyPageService.chatAboutMaterial(
                    dbUser,
                    material,
                    question,
                    language
            );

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

    private User getDbUserIfNotGuest(UserSessionDto loginUser) {
        if (loginUser == null || loginUser.isGuest()) {
            return null;
        }

        return userRepository.findById(loginUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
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