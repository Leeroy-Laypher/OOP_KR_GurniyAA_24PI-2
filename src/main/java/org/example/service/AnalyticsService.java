package org.example.service;

import org.example.model.Author;
import org.example.model.Publication;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsService {

    public double calculateWeight(Publication pub) {
        double typeWeight = switch (pub.getTypeName()) {
            case "Journal Article" -> 3.0;
            case "Conference Paper" -> 2.0;
            case "Book Chapter" -> 1.0;
            default -> 1.0;
        };
        int currentYear = java.time.Year.now().getValue();
        int yearsSince = currentYear - pub.getYear().getValue();
        double recencyFactor = Math.max(0.5, 1.0 - (yearsSince * 0.1));
        return typeWeight * recencyFactor + (pub.getCitationCount() * 0.05);
    }

    public Map<Author, Double> rankAuthorsByImpact(List<Publication> publications) {
        return publications.stream()
                .filter(p -> p.getAuthor() != null)
                .collect(Collectors.groupingBy(
                        Publication::getAuthor,
                        Collectors.summingDouble(this::calculateWeight)
                ));
    }
}