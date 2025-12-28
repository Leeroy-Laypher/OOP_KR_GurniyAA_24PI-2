package org.example.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.YearDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.YearSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.time.Year;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = JournalArticle.class, name = "journal"),
        @JsonSubTypes.Type(value = ConferencePaper.class, name = "conference"),
        @JsonSubTypes.Type(value = BookChapter.class, name = "book")
})
public abstract class Publication implements Citable {
    protected String title;
    protected Author author;
    @JsonSerialize(using = YearSerializer.class)
    @JsonDeserialize(using = YearDeserializer.class)
    protected Year year;
    protected int citationCount;

    public Publication() {}

    public Publication(String title, Author author, Year year, int citationCount) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.citationCount = citationCount;
    }

    // Геттеры и сеттеры
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
    public Year getYear() { return year; }
    public void setYear(Year year) { this.year = year; }
    public int getCitationCount() { return citationCount; }
    public void setCitationCount(int citationCount) { this.citationCount = citationCount; }

    public abstract String getTypeName();
}