package com.example.studyassistant.service;

import com.example.studyassistant.dto.HistoryDto;
import com.example.studyassistant.entity.History;
import com.example.studyassistant.entity.User;
import com.example.studyassistant.repository.HistoryRepository;
import com.example.studyassistant.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class HistoryService {

    private final HistoryRepository historyRepository;
    private final UserRepository userRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HistoryService(HistoryRepository historyRepository, UserRepository userRepository) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    public void saveHistory(Long userId, String type, String content, Double score, String title) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        History history = new History();
        history.setUser(user);
        history.setType(type);
        history.setContent(content);
        history.setScore(score);
        history.setTitle(title);

        historyRepository.save(history);
    }

    public List<HistoryDto> getHistoryByUser(Long userId) {
        return historyRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<HistoryDto> getAllHistory() {
        return historyRepository.findAllByOrderByDateDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public void deleteHistoryEntry(Long historyId, Long userId) {
        History history = historyRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History not found"));

        if (!history.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        historyRepository.delete(history);
    }

    public void deleteHistoryEntryAdmin(Long historyId) {
        historyRepository.deleteById(historyId);
    }

    public void clearHistory(Long userId) {
        List<History> histories = historyRepository.findByUserIdOrderByDateDesc(userId);
        historyRepository.deleteAll(histories);
    }

    private HistoryDto toDto(History history) {
        return new HistoryDto(
                history.getId(),
                history.getType(),
                history.getContent(),
                history.getScore(),
                history.getTitle(),
                history.getDate() == null ? "" : history.getDate().format(formatter)
        );
    }
}