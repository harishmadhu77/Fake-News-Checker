package com.example.fakenews.service;

import com.example.fakenews.model.ModelMetrics;
import com.example.fakenews.model.NewsLabel;
import com.example.fakenews.model.NewsRecord;
import com.example.fakenews.model.PredictionResult;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class NaiveBayesClassifier {
    private final TextCleaner textCleaner;
    private final Map<NewsLabel, Map<String, Integer>> wordCounts = new EnumMap<>(NewsLabel.class);
    private final Map<NewsLabel, Integer> documentCounts = new EnumMap<>(NewsLabel.class);
    private final Map<NewsLabel, Integer> totalWordCounts = new EnumMap<>(NewsLabel.class);
    private final Set<String> vocabulary = new HashSet<>();
    private int totalDocuments;

    public NaiveBayesClassifier(TextCleaner textCleaner) {
        this.textCleaner = textCleaner;
    }

    public void train(List<NewsRecord> records) {
        reset();
        for (NewsRecord record : records) {
            documentCounts.merge(record.label(), 1, Integer::sum);
            totalDocuments++;
            Map<String, Integer> counts = wordCounts.computeIfAbsent(record.label(), ignored -> new HashMap<>());
            for (String word : words(record.headline())) {
                counts.merge(word, 1, Integer::sum);
                totalWordCounts.merge(record.label(), 1, Integer::sum);
                vocabulary.add(word);
            }
        }
    }

    public PredictionResult predict(String headline) {
        if (totalDocuments == 0) {
            throw new IllegalStateException("The classifier has not been trained.");
        }

        Map<NewsLabel, Double> scores = new EnumMap<>(NewsLabel.class);
        for (NewsLabel label : NewsLabel.values()) {
            double score = Math.log((double) documentCounts.getOrDefault(label, 0) / totalDocuments);
            int denominator = totalWordCounts.getOrDefault(label, 0) + vocabulary.size();
            for (String word : words(headline)) {
                int count = wordCounts.getOrDefault(label, Map.of()).getOrDefault(word, 0);
                score += Math.log((count + 1.0) / denominator);
            }
            scores.put(label, score);
        }

        NewsLabel label = scores.get(NewsLabel.FAKE) >= scores.get(NewsLabel.REAL)
                ? NewsLabel.FAKE : NewsLabel.REAL;
        double confidence = probability(scores, label);
        return new PredictionResult(label, confidence);
    }

    public ModelMetrics evaluate(List<NewsRecord> testRecords) {
        int truePositive = 0;
        int falsePositive = 0;
        int falseNegative = 0;
        int trueNegative = 0;

        for (NewsRecord record : testRecords) {
            NewsLabel predicted = predict(record.headline()).label();
            if (record.label() == NewsLabel.FAKE && predicted == NewsLabel.FAKE) {
                truePositive++;
            } else if (record.label() == NewsLabel.REAL && predicted == NewsLabel.FAKE) {
                falsePositive++;
            } else if (record.label() == NewsLabel.FAKE && predicted == NewsLabel.REAL) {
                falseNegative++;
            } else {
                trueNegative++;
            }
        }

        int total = testRecords.size();
        double accuracy = safeDivide(truePositive + trueNegative, total);
        double precision = safeDivide(truePositive, truePositive + falsePositive);
        double recall = safeDivide(truePositive, truePositive + falseNegative);
        return new ModelMetrics(accuracy, precision, recall);
    }

    private List<String> words(String headline) {
        String cleaned = textCleaner.clean(headline);
        return cleaned.isEmpty() ? List.of() : Arrays.asList(cleaned.split("\\s+"));
    }

    private double probability(Map<NewsLabel, Double> scores, NewsLabel label) {
        double max = Math.max(scores.get(NewsLabel.FAKE), scores.get(NewsLabel.REAL));
        double fakeWeight = Math.exp(scores.get(NewsLabel.FAKE) - max);
        double realWeight = Math.exp(scores.get(NewsLabel.REAL) - max);
        double total = fakeWeight + realWeight;
        return label == NewsLabel.FAKE ? fakeWeight / total : realWeight / total;
    }

    private double safeDivide(int numerator, int denominator) {
        return denominator == 0 ? 0.0 : (double) numerator / denominator;
    }

    private void reset() {
        wordCounts.clear();
        documentCounts.clear();
        totalWordCounts.clear();
        vocabulary.clear();
        totalDocuments = 0;
    }
}
