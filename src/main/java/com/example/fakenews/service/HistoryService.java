package com.example.fakenews.service;

import com.example.fakenews.entity.PredictionHistory;
import com.example.fakenews.model.HistoryResponse;
import com.example.fakenews.model.NewsLabel;
import com.example.fakenews.repository.PredictionHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class HistoryService {
    private final PredictionHistoryRepository repository;

    public HistoryService(PredictionHistoryRepository repository) {
        this.repository = repository;
    }

    public void save(String headline, NewsLabel label, double confidence) {
        repository.save(new PredictionHistory(headline, label, confidence, Instant.now()));
    }

    public List<HistoryResponse> recentChecks() {
        return repository.findTop10ByOrderByCheckedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private HistoryResponse toResponse(PredictionHistory history) {
        String label = history.getLabel() == NewsLabel.FAKE ? "Likely Fake" : "Likely Real";
        return new HistoryResponse(
                history.getId(),
                history.getHeadline(),
                label,
                history.getConfidence(),
                history.getCheckedAt());
    }
}
