package com.example.fakenews.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.dataset")
public record DatasetProperties(String fakeFile, String realFile, long seed) {
}
