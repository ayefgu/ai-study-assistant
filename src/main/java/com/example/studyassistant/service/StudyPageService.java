package com.example.studyassistant.service;

import com.example.studyassistant.entity.User;
import org.springframework.stereotype.Service;

@Service
public class StudyPageService {

    private final OpenAiService openAiService;
    private final HistorySaveService historySaveService;

    public StudyPageService(
            OpenAiService openAiService,
            HistorySaveService historySaveService
    ) {
        this.openAiService = openAiService;
        this.historySaveService = historySaveService;
    }

    public String generateStudyByTopic(User user, String topic, String language) {
        if (topic == null || topic.isBlank()) {
            throw new RuntimeException("Write a study topic first");
        }

        String safeTopic = topic.trim();

        String prompt = """
                You are an AI study assistant.

                The student wants to study this topic:
                %s

                Write a complete study material in %s.

                Requirements:
                - Explain the topic clearly from the beginning
                - Make it beginner-friendly
                - Include key concepts
                - Include important terms
                - Include examples
                - Include a short summary
                - Include what the student should memorize
                - Include 3 practice questions at the end
                - Do not make it too short
                - Write like a teacher helping a student study
                """.formatted(safeTopic, language);

        String result = openAiService.generateText(prompt);

        if (user != null) {
            String title = generateHistoryTitle(safeTopic, language);

            String resumableMaterial = """
                    Topic:
                    %s

                    Study Material:
                    %s
                    """.formatted(safeTopic, result);

            saveHistorySafely(
                    user,
                    "STUDY_TOPIC",
                    title,
                    result,
                    null,
                    resumableMaterial,
                    language,
                    "topic"
            );
        }

        return result;
    }

    public String generateStudyResponse(User user, String text, String mode, String language) {
        String option = mode == null ? "custom" : mode.toLowerCase();

        String prompt;

        switch (option) {
            case "translate" -> prompt = """
                    Translate the following text fully into %s.
                    
                    Rules:
                    - Do not summarize
                    - Do not skip anything important
                    - Keep the original meaning
                    - Keep details, examples, and structure as much as possible
                    
                    Text:
                    %s
                    """.formatted(language, text);

            case "explanation" -> prompt = """
                    Explain the following study material in %s.
                    
                    Rules:
                    - Give a long, detailed explanation
                    - Explain step by step
                    - Make it very clear and easy to understand
                    - Do not make it too short
                    - Explain small details too
                    - Write like a teacher helping a student understand deeply
                    - If there are difficult words, explain them
                    - If there are processes or logic, explain them in order
                    - Keep the explanation beginner-friendly but rich and detailed
                    
                    Text:
                    %s
                    """.formatted(language, text);

            case "summarize" -> prompt = """
                    Summarize the following study material clearly in %s.
                    
                    Rules:
                    - Keep the key meaning
                    - Be easy to understand
                    
                    Text:
                    %s
                    """.formatted(language, text);

            case "keypoints" -> prompt = """
                    Extract the key points from the following study material in %s.
                    
                    Rules:
                    - Use bullet points
                    - Keep it clear and simple
                    
                    Text:
                    %s
                    """.formatted(language, text);

            default -> prompt = """
                    Help the student with this material in %s.
                    
                    Text:
                    %s
                    """.formatted(language, text);
        }

        String result = openAiService.generateText(prompt);

        if (user != null) {
            String title = generateHistoryTitle(text, language);

            saveHistorySafely(
                    user,
                    "STUDY",
                    title,
                    result,
                    null,
                    text,
                    language,
                    option
            );
        }

        return result;
    }

    public String generateStudyResponse(String text, String mode, String language) {
        return generateStudyResponse(null, text, mode, language);
    }

    public String chatAboutMaterial(User user, String material, String question, String language) {
        if (question == null || question.isBlank()) {
            throw new RuntimeException("Write a question first");
        }

        String prompt = """
                You are helping a student study.
                
                Study material:
                %s
                
                Student question:
                %s
                
                Answer clearly in %s.
                Use the same selected output language consistently.
                """.formatted(material, question, language);

        String result = openAiService.generateText(prompt);

        if (user != null) {
            String title = generateHistoryTitle(question, language);

            saveHistorySafely(
                    user,
                    "STUDY_CHAT",
                    title,
                    "Question:\n" + question + "\n\nAnswer:\n" + result,
                    null,
                    material,
                    language,
                    "chat"
            );
        }

        return result;
    }

    public String chatAboutMaterial(String material, String question, String language) {
        return chatAboutMaterial(null, material, question, language);
    }

    public String generateHistoryTitle(String text, String language) {
        String safeText = text == null ? "" : text.substring(0, Math.min(text.length(), 1000));

        if (safeText.isBlank()) {
            return "Untitled";
        }

        String prompt = """
                Create a very short title for this study content.
                
                Rules:
                - maximum 4 to 6 words
                - no quotes
                - no full sentence
                - no explanation
                - just the topic title
                - output in %s
                
                Text:
                %s
                """.formatted(language, safeText);

        try {
            String title = openAiService.generateText(prompt)
                    .replace("\n", " ")
                    .replace("\"", "")
                    .replace("'", "")
                    .trim();

            if (title.length() > 80) {
                title = title.substring(0, 80).trim();
            }

            return title.isBlank() ? createFallbackTitle(safeText) : title;

        } catch (Exception e) {
            return createFallbackTitle(safeText);
        }
    }

    private String createFallbackTitle(String text) {
        if (text == null || text.isBlank()) {
            return "Untitled";
        }

        String title = text
                .replace("\n", " ")
                .replace("\r", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (title.length() > 80) {
            title = title.substring(0, 80).trim();
        }

        return title.isBlank() ? "Untitled" : title;
    }

    private void saveHistorySafely(
            User user,
            String type,
            String title,
            String content,
            Double score,
            String sourceText,
            String language,
            String mode
    ) {
        try {
            historySaveService.saveHistory(
                    user,
                    type,
                    title,
                    content,
                    score,
                    sourceText,
                    language,
                    mode
            );
        } catch (Exception e) {
            System.err.println("History save failed: " + e.getMessage());
        }
    }

    public String normalizeMode(String mode) {
        if (mode == null) {
            return "custom";
        }

        return switch (mode.toLowerCase()) {
            case "translate" -> "translate";
            case "explanation" -> "explanation";
            case "summarize" -> "summarize";
            case "key points", "keypoints" -> "keypoints";
            default -> mode.toLowerCase();
        };
    }
}