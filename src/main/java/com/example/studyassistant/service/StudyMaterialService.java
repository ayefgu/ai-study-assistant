package com.example.studyassistant.service;

import com.example.studyassistant.dto.StudyMaterialDto;
import com.example.studyassistant.entity.StudyMaterial;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.StudyMaterialRepository;
import com.example.studyassistant.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class StudyMaterialService {

    private final StudyMaterialRepository studyMaterialRepository;
    private final UserRepository userRepository;
    private final FileTextExtractorService fileTextExtractorService;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public StudyMaterialService(
            StudyMaterialRepository studyMaterialRepository,
            UserRepository userRepository,
            FileTextExtractorService fileTextExtractorService
    ) {
        this.studyMaterialRepository = studyMaterialRepository;
        this.userRepository = userRepository;
        this.fileTextExtractorService = fileTextExtractorService;
    }

    public List<StudyMaterialDto> getAllMaterials() {
        return studyMaterialRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public void uploadMaterial(
            Long adminId,
            String title,
            String category,
            String tags,
            String pastedContent,
            MultipartFile file
    ) {
        if (title == null || title.isBlank()) {
            throw new RuntimeException("Title is required");
        }

        if (category == null || category.isBlank()) {
            throw new RuntimeException("Category is required");
        }

        StringBuilder contentBuilder = new StringBuilder();

        if (pastedContent != null && !pastedContent.isBlank()) {
            contentBuilder.append(pastedContent.trim());
        }

        if (file != null && !file.isEmpty()) {
            String fileText = fileTextExtractorService.extractText(file);

            if (!contentBuilder.isEmpty()) {
                contentBuilder.append("\n\n");
            }

            contentBuilder.append(fileText.trim());
        }

        String finalContent = contentBuilder.toString().trim();

        if (finalContent.isBlank()) {
            throw new RuntimeException("Upload a file or paste material content.");
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        StudyMaterial material = new StudyMaterial();
        material.setTitle(title.trim());
        material.setCategory(category.trim());
        material.setTags(tags == null ? "" : tags.trim());
        material.setContent(finalContent);
        material.setUploadedBy(admin);

        studyMaterialRepository.save(material);
    }

    public void deleteMaterial(Long materialId) {
        StudyMaterial material = studyMaterialRepository.findById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found"));

        studyMaterialRepository.delete(material);
    }

    private StudyMaterialDto toDto(StudyMaterial material) {
        String content = material.getContent() == null ? "" : material.getContent();

        String preview = content.length() > 500
                ? content.substring(0, 500) + "..."
                : content;

        String uploadedByEmail = material.getUploadedBy() == null
                ? "Unknown"
                : material.getUploadedBy().getEmail();

        String createdAt = material.getCreatedAt() == null
                ? ""
                : material.getCreatedAt().format(formatter);

        return new StudyMaterialDto(
                material.getId(),
                material.getTitle(),
                material.getCategory(),
                material.getTags(),
                preview,
                uploadedByEmail,
                createdAt
        );
    }
}