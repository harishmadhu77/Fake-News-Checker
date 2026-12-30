package com.example.fakenews.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PredictionRequest(
        @NotBlank(message = "Headline is required.")
        @Size(max = 500, message = "Headline must be 500 characters or fewer.")
        String headline) {
}
