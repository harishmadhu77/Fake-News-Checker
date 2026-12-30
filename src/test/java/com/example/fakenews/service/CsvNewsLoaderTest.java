package com.example.fakenews.service;

import com.example.fakenews.model.NewsLabel;
import com.example.fakenews.model.NewsRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvNewsLoaderTest {
    @TempDir
    Path tempDirectory;

    @Test
    void loadsTitlesAndSkipsEmptyHeadlines() throws Exception {
        Path fake = writeCsv("fake.csv", "title,text\n\"Fake, headline\",text\n,empty title");
        Path real = writeCsv("true.csv", "title,text\n\"A \"\"quoted\"\" headline\",text");

        List<NewsRecord> records = new CsvNewsLoader().load(fake, real);

        assertEquals(2, records.size());
        assertEquals("Fake, headline", records.get(0).headline());
        assertEquals(NewsLabel.FAKE, records.get(0).label());
        assertEquals("A \"quoted\" headline", records.get(1).headline());
        assertEquals(NewsLabel.REAL, records.get(1).label());
    }

    @Test
    void rejectsMissingDataset() {
        Path fake = tempDirectory.resolve("missing.csv");
        Path real = writeCsv("true.csv", "title,text\nReal headline,text");

        assertThrows(IOException.class, () -> new CsvNewsLoader().load(fake, real));
    }

    @Test
    void rejectsFilesWithoutHeadlines() {
        Path fake = writeCsv("fake.csv", "title,text\n,text");
        Path real = writeCsv("true.csv", "title,text\n,text");

        assertThrows(IllegalArgumentException.class, () -> new CsvNewsLoader().load(fake, real));
    }

    private Path writeCsv(String name, String content) {
        try {
            Path path = tempDirectory.resolve(name);
            Files.writeString(path, content, StandardCharsets.UTF_8);
            return path;
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }
}
