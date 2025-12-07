package util;

public class InputValidator {
    
    /**
     * Validates that the input string contains only allowed characters
     * @param input The input string to validate
     * @param allowedPattern Regex pattern of allowed characters
     * @return true if input matches the allowed pattern, false otherwise
     */
    public static boolean isValidInput(String input, String allowedPattern) {
        if (input == null) {
            return false;
        }
        return input.matches(allowedPattern);
    }
    
    /**
     * Sanitizes input by removing potentially dangerous characters
     * @param input The input string to sanitize
     * @return Sanitized string
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        
        // Remove or escape potentially dangerous characters
        return input.replaceAll("[<>\"'%;()&]", "");
    }
    
    /**
     * Validates email format
     * @param email The email to validate
     * @return true if email is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    
    /**
     * Validates if a string is a valid ISBN
     * @param isbn The ISBN to validate
     * @return true if ISBN is valid, false otherwise
     */
    public static boolean isValidISBN(String isbn) {
        if (isbn == null) {
            return false;
        }
        
        // Check if ISBN matches 10 or 13 digit format with optional hyphens
        String cleanISBN = isbn.replaceAll("-", "");
        return cleanISBN.matches("\\d{10}|\\d{13}");
    }
    
    /**
     * Validates if a string is not empty and within the specified length
     * @param input The input to validate
     * @param minLength Minimum allowed length
     * @param maxLength Maximum allowed length
     * @return true if input is valid, false otherwise
     */
    public static boolean isLengthValid(String input, int minLength, int maxLength) {
        if (input == null) {
            return false;
        }
        int length = input.trim().length();
        return length >= minLength && length <= maxLength;
    }
    
    /**
     * Validates if a string contains only alphanumeric characters and spaces
     * @param input The input to validate
     * @return true if input is valid, false otherwise
     */
    public static boolean isAlphanumericWithSpaces(String input) {
        if (input == null) {
            return false;
        }
        return input.matches("^[a-zA-Z0-9\\s]+$");
    }
    
    /**
     * Validates if a string contains only alphanumeric characters, spaces, and common punctuation
     * @param input The input to validate
     * @return true if input is valid, false otherwise
     */
    public static boolean isValidTextWithPunctuation(String input) {
        if (input == null) {
            return false;
        }
        return input.matches("^[a-zA-Z0-9\\s\\-_,.!?;:'\"()]+$");
    }
}