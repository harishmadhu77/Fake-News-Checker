package com.example.fakenews.model;

import java.time.Instant;

public record HistoryResponse(
        Long id,
        String headline,
        String label,
        double confidence,
        Instant checkedAt) {
}
