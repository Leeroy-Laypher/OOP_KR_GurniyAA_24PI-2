package org.example.service;

import org.example.model.Publication;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PublicationService {
    private final List<Publication> publications = new ArrayList<>();

    public void addPublication(Publication pub) {
        publications.add(pub);
    }

    public void removePublication(Publication pub) {
        publications.remove(pub);
    }

    public List<Publication> getAllPublications() {
        return new ArrayList<>(publications);
    }

    public List<Publication> filterByAuthor(String authorName) {
        if (authorName == null || authorName.trim().isEmpty()) return getAllPublications();
        return publications.stream()
                .filter(p -> p.getAuthor() != null &&
                        p.getAuthor().getName().toLowerCase().contains(authorName.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Publication> filterByYear(int year) {
        return publications.stream()
                .filter(p -> p.getYear().getValue() == year)
                .collect(Collectors.toList());
    }

    public List<Publication> filterByType(String typeName) {
        if (typeName == null || typeName.equals("All") || typeName.equals("Все"))
            return getAllPublications();
        return publications.stream()
                .filter(p -> {
                    String publicationType = p.getTypeName();
                    return publicationType.equals(typeName) ||
                            publicationType.equals(convertToInternalType(typeName));
                })
                .collect(Collectors.toList());
    }

    private String convertToInternalType(String displayType) {
        return switch (displayType) {
            case "Статья в журнале" -> "JournalArticle";
            case "Доклад конференции" -> "ConferencePaper";
            case "Глава книги" -> "BookChapter";
            default -> displayType;
        };
    }
}