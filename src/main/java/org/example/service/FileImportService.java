package org.example.service;

import org.example.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FileImportService {

    public static List<Publication> importPublicationsFromFile(Path filePath) throws IOException, IllegalArgumentException {
        List<Publication> publications = new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath);
        List<String> currentBlock = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) {
                if (!currentBlock.isEmpty()) {
                    Publication pub = parsePublicationBlock(currentBlock);
                    publications.add(pub);
                    currentBlock.clear();
                }
            } else {
                currentBlock.add(line);
            }
        }
        if (!currentBlock.isEmpty()) {
            Publication pub = parsePublicationBlock(currentBlock);
            publications.add(pub);
        }

        return publications;
    }

    private static Publication parsePublicationBlock(List<String> block) {
        Map<String, String> fields = new java.util.HashMap<>();
        for (String line : block) {
            int idx = line.indexOf(':');
            if (idx > 0) {
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                fields.put(key, value);
            }
        }

        String type = fields.get("Тип");
        String title = fields.get("Название");
        String authorName = fields.get("Автор");
        String affiliation = fields.get("Организация");
        String yearStr = fields.get("Год");
        String citationStr = fields.get("Цитирования");

        if (type == null || title == null || authorName == null || yearStr == null) {
            throw new IllegalArgumentException("Отсутствуют обязательные поля: Тип, Название, Автор, Год");
        }

        if (authorName.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Имя автора не может содержать цифры: '" + authorName + "'");
        }

        if (yearStr.isEmpty()) {
            throw new IllegalArgumentException("Год не может быть пустым.");
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
            if (year < 1900 || year > 2025) {
                throw new IllegalArgumentException("Год '" + yearStr + "' должен быть числом в диапазоне 1900–2025.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Год '" + yearStr + "' должен быть числом в диапазоне 1900–2025.");
        }

        int citations = 0;
        if (citationStr != null && !citationStr.isEmpty()) {
            try {
                citations = Integer.parseInt(citationStr);
            } catch (NumberFormatException ignored) {}
        }

        Author author = new Author(authorName, affiliation);

        switch (type) {
            case "Статья в журнале": {
                String journal = fields.get("Название журнала");
                String volumeStr = fields.get("Том");
                String issueStr = fields.get("Номер");
                int volume = parseOptionalInt(volumeStr, 0);
                int issue = parseOptionalInt(issueStr, 0);
                return new JournalArticle(title, author, Year.of(year), citations, journal, volume, issue);
            }
            case "Доклад конференции": {
                String conf = fields.get("Название конференции");
                String location = fields.get("Место проведения");
                return new ConferencePaper(title, author, Year.of(year), citations, conf, location);
            }
            case "Глава книги": {
                String book = fields.get("Название книги");
                String editors = fields.get("Редакторы");
                String publisher = fields.get("Издательство");
                return new BookChapter(title, author, Year.of(year), citations, book, editors, publisher);
            }
            default:
                throw new IllegalArgumentException("Неизвестный тип публикации: " + type);
        }
    }

    private static int parseOptionalInt(String str, int defaultValue) {
        if (str == null || str.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}