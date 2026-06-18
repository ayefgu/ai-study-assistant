package com.example.studyassistant.controller;

import com.example.studyassistant.dto.UserSessionDto;
import com.example.studyassistant.security.SessionUtil;
import com.example.studyassistant.service.StudyMaterialService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/materials")
public class AdminMaterialController {

    private final StudyMaterialService studyMaterialService;

    public AdminMaterialController(StudyMaterialService studyMaterialService) {
        this.studyMaterialService = studyMaterialService;
    }

    @GetMapping
    public String materialsPage(HttpSession session, Model model) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.isAdmin()) {
            return "redirect:/home";
        }

        model.addAttribute("user", user);
        model.addAttribute("materials", studyMaterialService.getAllMaterials());

        return "admin/materials";
    }

    @PostMapping("/upload")
    public String uploadMaterial(
            @RequestParam("title") String title,
            @RequestParam("category") String category,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.isAdmin()) {
            return "redirect:/home";
        }

        try {
            studyMaterialService.uploadMaterial(
                    user.getId(),
                    title,
                    category,
                    tags,
                    content,
                    file
            );

            redirectAttributes.addFlashAttribute("success", "Material uploaded to database!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/materials";
    }

    @PostMapping("/delete/{id}")
    public String deleteMaterial(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        UserSessionDto user = SessionUtil.getLoginUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.isAdmin()) {
            return "redirect:/home";
        }

        try {
            studyMaterialService.deleteMaterial(id);
            redirectAttributes.addFlashAttribute("success", "Material deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/materials";
    }
}