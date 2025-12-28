package org.example.model;

import java.time.Year;

public class ConferencePaper extends Publication {
    private String conferenceName;
    private String location;

    public ConferencePaper(String title, Author author, Year year, int citationCount,
                           String conferenceName, String location) {
        super(title, author, year, citationCount);
        this.conferenceName = conferenceName;
        this.location = location;
    }

    public String getConferenceName() { return conferenceName; }
    public void setConferenceName(String conferenceName) { this.conferenceName = conferenceName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    @Override
    public String getTypeName() {
        return "Доклад конференции";
    }
}