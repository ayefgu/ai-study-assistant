package com.example.studyassistant.service;

import org.springframework.stereotype.Service;

@Service
public class StudyPageService {

    private final OpenAiService openAiService;

    public StudyPageService(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    public String generateStudyResponse(String text, String mode, String language) {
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

        return openAiService.generateText(prompt);
    }

    public String chatAboutMaterial(String material, String question, String language) {
        String prompt = """
                You are helping a student study.
                
                Study material:
                %s
                
                Student question:
                %s
                
                Answer clearly in %s.
                Use the same selected output language consistently.
                """.formatted(material, question, language);

        return openAiService.generateText(prompt);
    }

    public String generateHistoryTitle(String text, String language) {
        String safeText = text == null ? "" : text.substring(0, Math.min(text.length(), 1000));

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

        String title = openAiService.generateText(prompt)
                .replace("\n", " ")
                .replace("\"", "")
                .replace("'", "")
                .trim();

        if (title.length() > 80) {
            title = title.substring(0, 80).trim();
        }

        return title.isBlank() ? "Untitled" : title;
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