package com.example.fakenews.service;

import com.example.fakenews.model.NewsLabel;
import com.example.fakenews.model.NewsRecord;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvNewsLoader {
    public List<NewsRecord> load(Path fakeFile, Path realFile) throws IOException {
        List<NewsRecord> records = new ArrayList<>();
        records.addAll(loadFile(fakeFile, NewsLabel.FAKE));
        records.addAll(loadFile(realFile, NewsLabel.REAL));
        if (records.isEmpty()) {
            throw new IllegalArgumentException("No non-empty headlines were found in either CSV file.");
        }
        return records;
    }

    private List<NewsRecord> loadFile(Path file, NewsLabel label) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IOException("Dataset file not found: " + file);
        }

        List<NewsRecord> records = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String headerLine = readLogicalRow(reader);
            if (headerLine == null) {
                throw new IOException("Dataset file is empty: " + file);
            }

            int titleIndex = findTitleColumn(parseCsvLine(headerLine));
            if (titleIndex < 0) {
                throw new IOException("Missing 'title' column in " + file);
            }

            String row;
            while ((row = readLogicalRow(reader)) != null) {
                List<String> fields = parseCsvLine(row);
                if (titleIndex >= fields.size()) {
                    continue;
                }
                String headline = fields.get(titleIndex).trim();
                if (!headline.isEmpty()) {
                    records.add(new NewsRecord(headline, label));
                }
            }
        }
        return records;
    }

    private int findTitleColumn(List<String> headers) {
        for (int i = 0; i < headers.size(); i++) {
            String header = headers.get(i).trim();
            if (i == 0) {
                header = header.replace("\uFEFF", "");
            }
            if (header.equalsIgnoreCase("title")) {
                return i;
            }
        }
        return -1;
    }

    private String readLogicalRow(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            return null;
        }
        StringBuilder row = new StringBuilder(line);
        while (hasUnclosedQuote(row.toString())) {
            String nextLine = reader.readLine();
            if (nextLine == null) {
                throw new IOException("Unclosed quoted field in CSV.");
            }
            row.append('\n').append(nextLine);
        }
        return row.toString();
    }

    private boolean hasUnclosedQuote(String value) {
        boolean insideQuotes = false;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == '"') {
                if (insideQuotes && i + 1 < value.length() && value.charAt(i + 1) == '"') {
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            }
        }
        return insideQuotes;
    }

    private List<String> parseCsvLine(String line) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ',' && !insideQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }
        if (insideQuotes) {
            throw new IOException("Unclosed quoted field in CSV.");
        }
        fields.add(field.toString());
        return fields;
    }
}
