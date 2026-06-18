package com.example.studyassistant.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@Service
public class FileTextExtractorService {

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Upload file first");
        }

        String contentType = file.getContentType();
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();

        try {
            if ("text/plain".equals(contentType) || filename.endsWith(".txt")) {
                return new String(file.getBytes(), StandardCharsets.UTF_8);
            }

            if ("application/pdf".equals(contentType) || filename.endsWith(".pdf")) {
                try (PDDocument document = PDDocument.load(file.getBytes())) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    return stripper.getText(document);
                }
            }

            throw new RuntimeException("Unsupported file type. Please upload TXT or PDF.");

        } catch (Exception e) {
            throw new RuntimeException("Failed to read the file: " + e.getMessage());
        }
    }
}