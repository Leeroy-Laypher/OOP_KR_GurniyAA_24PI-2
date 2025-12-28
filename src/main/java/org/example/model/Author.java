package org.example.model;

import java.util.Objects;

public class Author {
    private String name;
    private String affiliation;

    public Author() {}

    public Author(String name, String affiliation) {
        this.name = name;
        this.affiliation = affiliation;
    }

    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAffiliation() { return affiliation; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Author author = (Author) o;
        return Objects.equals(name, author.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name + (affiliation != null ? " (" + affiliation + ")" : "");
    }
}