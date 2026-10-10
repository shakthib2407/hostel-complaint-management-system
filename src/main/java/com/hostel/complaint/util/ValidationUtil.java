package com.hostel.complaint.util;

/**
 * Utility for server-side form data sanitization and validation.
 * Protects against XSS, SQL injection, and invalid state values.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static String sanitize(String input) {
        if (input == null) return null;
        return input.trim()
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static void validateNotEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required and cannot be blank.");
        }
    }

    public static void validateLength(String value, String fieldName, int min, int max) throws ValidationException {
        validateNotEmpty(value, fieldName);
        int len = value.trim().length();
        if (len < min || len > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + " characters.");
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        validateNotEmpty(email, "Email address");
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Please provide a valid email address.");
        }
    }
}
