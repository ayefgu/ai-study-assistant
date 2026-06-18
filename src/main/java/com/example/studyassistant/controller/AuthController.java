package com.example.studyassistant.controller;

import com.example.studyassistant.dto.LoginRequest;
import com.example.studyassistant.dto.RegisterRequest;
import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping({"/", "/login"})
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(
            @ModelAttribute LoginRequest request,
            HttpSession session,
            Model model
    ) {
        try {
            UserSessionDto user = authService.login(request);
            SessionUtil.login(session, user);

            if ("admin".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin";
            }

            return "redirect:/home";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("loginRequest", request);
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @ModelAttribute RegisterRequest request,
            Model model
    ) {
        try {
            authService.register(request);
            model.addAttribute("success", "Account created successfully. Please log in.");
            model.addAttribute("loginRequest", new LoginRequest());
            return "auth/login";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registerRequest", request);
            return "auth/register";
        }
    }

    @PostMapping("/guest")
    public String guestLogin(HttpSession session) {
        UserSessionDto guest = authService.guestLogin();
        SessionUtil.login(session, guest);
        return "redirect:/home";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        SessionUtil.logout(session);
        return "redirect:/login";
    }
}