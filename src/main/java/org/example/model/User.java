package org.example.model;

public record User(String username, Role role) {

    public enum Role {
        READER("Читатель"),
        EDITOR("Редактор");

        private final String displayName;

        Role(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}