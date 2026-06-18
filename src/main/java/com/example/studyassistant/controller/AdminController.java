package com.example.studyassistant.controller;

import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.AdminService;
import com.example.studyassistant.service.HistoryReviewService;
import com.example.studyassistant.service.HistoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final HistoryService historyService;
    private final HistoryReviewService historyReviewService;

    public AdminController(
            AdminService adminService,
            HistoryService historyService,
            HistoryReviewService historyReviewService
    ) {
        this.adminService = adminService;
        this.historyService = historyService;
        this.historyReviewService = historyReviewService;
    }

    @GetMapping
    public String adminDashboard(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.isAdmin()) {
            return "redirect:/home";
        }

        model.addAttribute("user", user);
        model.addAttribute("stats", adminService.getDashboardStats());
        model.addAttribute("users", adminService.getUserActivitySummary());

        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String usersPage(
            @RequestParam(value = "search", required = false) String search,
            HttpSession session,
            Model model
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.isAdmin()) {
            return "redirect:/home";
        }

        model.addAttribute("user", user);
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("users", adminService.getUserActivitySummary(search));

        return "admin/users";
    }

    @GetMapping("/user/{id}")
    public String userHistoryPage(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto admin = SessionUtil.getLoginUser(session);

        if (admin == null) {
            return "redirect:/login";
        }

        if (!admin.isAdmin()) {
            return "redirect:/home";
        }

        try {
            model.addAttribute("user", admin);
            model.addAttribute("targetUser", adminService.getUserById(id));
            model.addAttribute("historyItems", historyService.getHistoryByUser(id));
            model.addAttribute("quizAttempts", historyReviewService.getQuizAttempts(id));
            model.addAttribute("flashcardsAttempts", historyReviewService.getFlashcardsAttempts(id));

            return "admin/user-history";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/users";
        }
    }

    @GetMapping("/history")
    public String allHistoryPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.isAdmin()) {
            return "redirect:/home";
        }

        model.addAttribute("user", user);
        model.addAttribute("historyItems", historyService.getAllHistory());

        return "admin/all-history";
    }

    @PostMapping("/users/{id}/make-admin")
    public String makeAdmin(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminService.updateUserRole(id, "admin");
            redirectAttributes.addFlashAttribute("success", "User is now admin");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/history/{id}/delete")
    public String deleteHistoryAdmin(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            historyService.deleteHistoryEntryAdmin(id);
            redirectAttributes.addFlashAttribute("success", "History deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/history";
    }

    @PostMapping("/user/{userId}/history/{historyId}/delete")
    public String deleteUserHistoryAdmin(
            @PathVariable Long userId,
            @PathVariable Long historyId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            historyService.deleteHistoryEntryAdmin(historyId);
            redirectAttributes.addFlashAttribute("success", "History deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/user/" + userId;
    }

    @PostMapping("/user/{userId}/quiz/{attemptId}/delete")
    public String deleteUserQuizAttemptAdmin(
            @PathVariable Long userId,
            @PathVariable Long attemptId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            historyReviewService.deleteQuizAttemptAdmin(attemptId);
            redirectAttributes.addFlashAttribute("success", "Quiz attempt deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/user/" + userId;
    }

    @PostMapping("/user/{userId}/flashcards/{attemptId}/delete")
    public String deleteUserFlashcardsAttemptAdmin(
            @PathVariable Long userId,
            @PathVariable Long attemptId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            historyReviewService.deleteFlashcardsAttemptAdmin(attemptId);
            redirectAttributes.addFlashAttribute("success", "Flashcards attempt deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/user/" + userId;
    }
}