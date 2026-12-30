package com.example.fakenews.service;

import com.example.fakenews.model.ModelMetrics;
import com.example.fakenews.model.NewsLabel;
import com.example.fakenews.model.NewsRecord;
import com.example.fakenews.model.PredictionResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NaiveBayesClassifierTest {
    private final NaiveBayesClassifier classifier =
            new NaiveBayesClassifier(new TextCleaner());

    @Test
    void predictsFakeHeadlineFromTrainingData() {
        classifier.train(List.of(
                new NewsRecord("shocking secret scandal", NewsLabel.FAKE),
                new NewsRecord("breaking scandal secret", NewsLabel.FAKE),
                new NewsRecord("government announces policy", NewsLabel.REAL),
                new NewsRecord("official report policy", NewsLabel.REAL)));

        PredictionResult result = classifier.predict("shocking secret scandal");

        assertEquals(NewsLabel.FAKE, result.label());
        assertTrue(result.confidence() > 0.5);
    }

    @Test
    void calculatesAccuracyPrecisionAndRecall() {
        classifier.train(List.of(
                new NewsRecord("fake scandal", NewsLabel.FAKE),
                new NewsRecord("fake hoax", NewsLabel.FAKE),
                new NewsRecord("official report", NewsLabel.REAL),
                new NewsRecord("government statement", NewsLabel.REAL)));

        ModelMetrics metrics = classifier.evaluate(List.of(
                new NewsRecord("fake scandal", NewsLabel.FAKE),
                new NewsRecord("official report", NewsLabel.REAL)));

        assertEquals(1.0, metrics.accuracy());
        assertEquals(1.0, metrics.precision());
        assertEquals(1.0, metrics.recall());
    }
}
