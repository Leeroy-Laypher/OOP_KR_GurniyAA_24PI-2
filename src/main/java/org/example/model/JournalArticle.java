package org.example.model;

import java.time.Year;

public class JournalArticle extends Publication {
    private String journalName;
    private int volume;
    private int issue;

    public JournalArticle(String title, Author author, Year year, int citationCount,
                          String journalName, int volume, int issue) {
        super(title, author, year, citationCount);
        this.journalName = journalName;
        this.volume = volume;
        this.issue = issue;
    }

    public String getJournalName() { return journalName; }
    public void setJournalName(String journalName) { this.journalName = journalName; }
    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }
    public int getIssue() { return issue; }
    public void setIssue(int issue) { this.issue = issue; }

    @Override
    public String getTypeName() {
        return "Статья в журнале";
    }
}