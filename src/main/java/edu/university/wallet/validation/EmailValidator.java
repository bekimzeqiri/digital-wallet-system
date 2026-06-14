package edu.university.wallet.validation;

public class EmailValidator {
    public boolean isValid(String email) {
        if (email == null) {
            return false;
        }

        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int lastAtIndex = trimmed.lastIndexOf('@');
        int lastDotIndex = trimmed.lastIndexOf('.');

        if (trimmed.length() < 5 || trimmed.contains(" ")) {
            return false;
        }
        if (atIndex <= 0 || atIndex != lastAtIndex) {
            return false;
        }
        if (lastDotIndex < atIndex + 2 || lastDotIndex == trimmed.length() - 1) {
            return false;
        }
        return !trimmed.startsWith(".") && !trimmed.endsWith(".");
    }
}
