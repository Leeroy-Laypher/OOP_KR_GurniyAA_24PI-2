package org.example.service;

import org.example.model.User;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private static final Map<String, String> USER_PASSWORDS = new HashMap<>();

    static {
        USER_PASSWORDS.put("reader", "reader123");
        USER_PASSWORDS.put("editor", "editor123");
    }

    public static User authenticate(String username, String password) {
        String correctPassword = USER_PASSWORDS.get(username.toLowerCase().trim());
        if (correctPassword != null && correctPassword.equals(password)) {
            User.Role role = "editor".equalsIgnoreCase(username) ? User.Role.EDITOR : User.Role.READER;
            return new User(username, role);
        }
        return null;
    }
}