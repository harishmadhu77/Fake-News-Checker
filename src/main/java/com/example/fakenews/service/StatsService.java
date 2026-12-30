package com.example.fakenews.service;

import com.example.fakenews.model.ModelMetrics;
import com.example.fakenews.model.StatsResponse;
import org.springframework.stereotype.Service;

@Service
public class StatsService {
    private final ModelTrainingService modelTrainingService;

    public StatsService(ModelTrainingService modelTrainingService) {
        this.modelTrainingService = modelTrainingService;
    }

    public StatsResponse getStats() {
        ModelMetrics metrics = modelTrainingService.getMetrics();
        return new StatsResponse(metrics.accuracy(), metrics.precision(), metrics.recall());
    }
}
