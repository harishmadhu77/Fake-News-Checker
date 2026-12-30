package com.example.fakenews.service;

import com.example.fakenews.model.NewsLabel;
import com.example.fakenews.model.PredictionResponse;
import com.example.fakenews.model.PredictionResult;
import org.springframework.stereotype.Service;

@Service
public class PredictionService {
    private final ModelTrainingService modelTrainingService;
    private final HistoryService historyService;

    public PredictionService(ModelTrainingService modelTrainingService, HistoryService historyService) {
        this.modelTrainingService = modelTrainingService;
        this.historyService = historyService;
    }

    public PredictionResponse predict(String headline) {
        PredictionResult result = modelTrainingService.predict(headline);
        historyService.save(headline, result.label(), result.confidence());
        String label = result.label() == NewsLabel.FAKE ? "Likely Fake" : "Likely Real";
        return new PredictionResponse(label, result.confidence());
    }
}
