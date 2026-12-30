package com.example.fakenews.service;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class TextCleaner {
    public String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase(Locale.ENGLISH)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim();
    }
}
