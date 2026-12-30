package com.example.fakenews.service;

import com.example.fakenews.config.DatasetProperties;
import com.example.fakenews.model.ModelMetrics;
import com.example.fakenews.model.NewsRecord;
import com.example.fakenews.model.PredictionResult;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class ModelTrainingService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModelTrainingService.class);

    private final CsvNewsLoader csvNewsLoader;
    private final NaiveBayesClassifier classifier;
    private final DatasetProperties properties;
    private ModelMetrics metrics;
    private String trainingError;

    public ModelTrainingService(
            CsvNewsLoader csvNewsLoader,
            NaiveBayesClassifier classifier,
            DatasetProperties properties) {
        this.csvNewsLoader = csvNewsLoader;
        this.classifier = classifier;
        this.properties = properties;
    }

    @PostConstruct
    public void train() {
        try {
            List<NewsRecord> records = csvNewsLoader.load(
                    Path.of(properties.fakeFile()),
                    Path.of(properties.realFile()));
            train(records);
            trainingError = null;
            LOGGER.info("Model trained with {} records.", records.size());
        } catch (IOException | IllegalArgumentException exception) {
            trainingError = exception.getMessage();
            LOGGER.error("Model is unavailable: {}", trainingError);
        }
    }

    public PredictionResult predict(String headline) {
        ensureReady();
        return classifier.predict(headline);
    }

    public ModelMetrics getMetrics() {
        ensureReady();
        return metrics;
    }

    private void train(List<NewsRecord> records) {
        if (records.size() < 2) {
            throw new IllegalArgumentException("At least two headlines are required for training.");
        }

        List<NewsRecord> shuffled = new ArrayList<>(records);
        Collections.shuffle(shuffled, new Random(properties.seed()));
        int testSize = Math.max(1, (int) Math.round(records.size() * 0.20));
        int trainSize = records.size() - testSize;
        if (trainSize == 0) {
            throw new IllegalArgumentException("The dataset must contain enough headlines for an 80/20 split.");
        }

        classifier.train(shuffled.subList(0, trainSize));
        metrics = classifier.evaluate(shuffled.subList(trainSize, records.size()));
    }

    private void ensureReady() {
        if (trainingError != null) {
            throw new ModelUnavailableException("The model is unavailable: " + trainingError);
        }
    }
}
