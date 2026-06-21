package com.example.studyassistant.service;

import com.example.studyassistant.entity.History;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.HistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HistorySaveService {

    private final HistoryRepository historyRepository;

    public HistorySaveService(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void saveHistory(
            User user,
            String type,
            String title,
            String content,
            Double score
    ) {
        saveHistory(user, type, title, content, score, null, null, null);
    }

    public void saveHistory(
            User user,
            String type,
            String title,
            String content,
            Double score,
            String sourceText,
            String language,
            String mode
    ) {
        if (user == null) {
            return;
        }

        History history = new History();
        history.setUser(user);
        history.setType(type);
        history.setTitle(title);
        history.setContent(content);
        history.setScore(score);
        history.setSourceText(sourceText);
        history.setLanguage(language);
        history.setMode(mode);

        historyRepository.save(history);
    }
}