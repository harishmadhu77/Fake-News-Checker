package com.example.fakenews.entity;

import com.example.fakenews.model.NewsLabel;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "prediction_history")
public class PredictionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String headline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NewsLabel label;

    @Column(nullable = false)
    private double confidence;

    @Column(nullable = false)
    private Instant checkedAt;

    protected PredictionHistory() {
    }

    public PredictionHistory(String headline, NewsLabel label, double confidence, Instant checkedAt) {
        this.headline = headline;
        this.label = label;
        this.confidence = confidence;
        this.checkedAt = checkedAt;
    }

    public Long getId() {
        return id;
    }

    public String getHeadline() {
        return headline;
    }

    public NewsLabel getLabel() {
        return label;
    }

    public double getConfidence() {
        return confidence;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }
}
