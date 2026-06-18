package com.example.studyassistant.controller;

import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.HistoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public String historyPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.isGuest()) {
            model.addAttribute("user", user);
            model.addAttribute("guestMessage", "History is not available for guests.");
            return "history";
        }

        model.addAttribute("user", user);
        model.addAttribute("historyItems", historyService.getHistoryByUser(user.getId()));

        return "history";
    }

    @PostMapping("/delete/{id}")
    public String deleteHistory(@PathVariable Long id, HttpSession session) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        historyService.deleteHistoryEntry(id, user.getId());

        return "redirect:/history";
    }

    @PostMapping("/clear")
    public String clearHistory(HttpSession session) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        historyService.clearHistory(user.getId());

        return "redirect:/history";
    }
}