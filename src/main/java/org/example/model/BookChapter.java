package org.example.model;

import java.time.Year;

public class BookChapter extends Publication {
    private String bookTitle;
    private String editors;
    private String publisher;

    public BookChapter() {}

    public BookChapter(String title, Author author, Year year, int citationCount,
                       String bookTitle, String editors, String publisher) {
        super(title, author, year, citationCount);
        this.bookTitle = bookTitle;
        this.editors = editors;
        this.publisher = publisher;
    }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getEditors() { return editors; }
    public void setEditors(String editors) { this.editors = editors; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    @Override
    public String getTypeName() {
        return "Глава книги";
    }
}