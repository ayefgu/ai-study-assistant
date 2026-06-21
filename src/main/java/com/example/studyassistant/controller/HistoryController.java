package com.example.studyassistant.controller;

import com.example.studyassistant.dto.ChatMessageDto;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.entity.History;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.HistoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;

@Controller
@RequestMapping("/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public String historyPage(
            @RequestParam(value = "category", defaultValue = "all") String category,
            HttpSession session,
            Model model
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isAdmin()) {
            return "redirect:/admin/history";
        }

        model.addAttribute("user", user);
        model.addAttribute("activeCategory", category);
        model.addAttribute("histories", historyService.getUserHistory(user.getId(), category));

        return "history";
    }

    @PostMapping("/{id}/continue")
    public String continueStudy(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            History history = historyService.getUserHistoryById(id, user.getId());

            String sourceText = history.getSourceText();

            if (sourceText == null || sourceText.isBlank()) {
                sourceText = history.getContent();
            }

            session.setAttribute("lastUploadedText", sourceText);
            session.setAttribute("lastUploadedFilename", "History: " + history.getTitle());
            session.setAttribute("lastResult", history.getContent() == null ? "" : history.getContent());
            session.setAttribute("studyLanguage", history.getLanguage() == null ? "English" : history.getLanguage());
            session.setAttribute("studyMode", history.getMode() == null ? "History" : history.getMode());
            session.setAttribute("chatHistory", new ArrayList<ChatMessageDto>());

            redirectAttributes.addFlashAttribute("success", "History material loaded. You can continue studying.");

            return "redirect:/study";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/history";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteHistory(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {
            historyService.deleteUserHistory(id, user.getId());
            redirectAttributes.addFlashAttribute("success", "History deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/history";
    }
}