package com.sis.utils;

import java.util.regex.Pattern;

/**
 * Validation Utility Class
 * Provides static methods for validating user input and student data.
 * Ensures data integrity before processing.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class Validation {
    
    // Regular expression patterns for validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\(?([0-9]{3})\\)?[-. ]?([0-9]{3})[-. ]?([0-9]{4})$"
    );
    
    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z\\s'-]{2,100}$"
    );
    
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile(
            "^\\d+$"
    );
    
    private static final Pattern COURSE_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9\\s&-]{2,100}$"
    );
    
    /**
     * Private constructor to prevent instantiation
     * This is a utility class with only static methods
     */
    private Validation() {
        throw new IllegalStateException("Utility class cannot be instantiated");
    }
    
    // ==================== Name Validation ====================
    
    /**
     * Validates a student name
     * Name must be 2-100 characters and contain only letters, spaces, hyphens, and apostrophes
     * 
     * @param name The name to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.failure("Name cannot be empty");
        }
        
        String trimmedName = name.trim();
        if (trimmedName.length() < 2) {
            return ValidationResult.failure("Name must be at least 2 characters long");
        }
        
        if (trimmedName.length() > 100) {
            return ValidationResult.failure("Name cannot exceed 100 characters");
        }
        
        if (!NAME_PATTERN.matcher(trimmedName).matches()) {
            return ValidationResult.failure("Name can only contain letters, spaces, hyphens, and apostrophes");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates an email address
     * Email must follow standard email format
     * 
     * @param email The email to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return ValidationResult.failure("Email cannot be empty");
        }
        
        String trimmedEmail = email.trim().toLowerCase();
        if (trimmedEmail.length() < 5) {
            return ValidationResult.failure("Email is too short");
        }
        
        if (trimmedEmail.length() > 100) {
            return ValidationResult.failure("Email cannot exceed 100 characters");
        }
        
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            return ValidationResult.failure("Invalid email format");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates a phone number
     * Accepts formats: (123) 456-7890, 123-456-7890, 123.456.7890, 1234567890
     * 
     * @param phone The phone number to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            // Phone is optional, so empty is valid
            return ValidationResult.success();
        }
        
        String trimmedPhone = phone.trim();
        if (!PHONE_PATTERN.matcher(trimmedPhone).matches()) {
            return ValidationResult.failure("Invalid phone number format. Use format: XXX-XXX-XXXX");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates a course name
     * 
     * @param course The course name to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validateCourse(String course) {
        if (course == null || course.trim().isEmpty()) {
            return ValidationResult.failure("Course cannot be empty");
        }
        
        String trimmedCourse = course.trim();
        if (trimmedCourse.length() < 2) {
            return ValidationResult.failure("Course must be at least 2 characters long");
        }
        
        if (trimmedCourse.length() > 100) {
            return ValidationResult.failure("Course cannot exceed 100 characters");
        }
        
        if (!COURSE_PATTERN.matcher(trimmedCourse).matches()) {
            return ValidationResult.failure("Course name contains invalid characters");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates a student ID
     * 
     * @param studentId The student ID to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validateStudentId(int studentId) {
        if (studentId <= 0) {
            return ValidationResult.failure("Student ID must be a positive number");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates an address
     * Address is optional, but if provided must be reasonable length
     * 
     * @param address The address to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validateAddress(String address) {
        if (address == null) {
            return ValidationResult.success();
        }
        
        String trimmedAddress = address.trim();
        if (trimmedAddress.isEmpty()) {
            return ValidationResult.success();
        }
        
        if (trimmedAddress.length() > 500) {
            return ValidationResult.failure("Address cannot exceed 500 characters");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates a username
     * 
     * @param username The username to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return ValidationResult.failure("Username cannot be empty");
        }
        
        String trimmedUsername = username.trim();
        if (trimmedUsername.length() < 3) {
            return ValidationResult.failure("Username must be at least 3 characters long");
        }
        
        if (trimmedUsername.length() > 50) {
            return ValidationResult.failure("Username cannot exceed 50 characters");
        }
        
        if (!trimmedUsername.matches("^[a-zA-Z0-9._-]+$")) {
            return ValidationResult.failure("Username can only contain letters, numbers, dots, underscores, and hyphens");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates a password
     * 
     * @param password The password to validate
     * @return ValidationResult Result containing success status and error message if any
     */
    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return ValidationResult.failure("Password cannot be empty");
        }
        
        if (password.length() < 6) {
            return ValidationResult.failure("Password must be at least 6 characters long");
        }
        
        if (password.length() > 100) {
            return ValidationResult.failure("Password cannot exceed 100 characters");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates a complete Student object
     * Performs all validations on student fields
     * 
     * @param name Student name
     * @param email Student email
     * @param course Course name
     * @param phone Phone number
     * @param address Address
     * @return ValidationResult Result containing overall validation status
     */
    public static ValidationResult validateStudentData(String name, String email, 
                                                       String course, String phone, 
                                                       String address) {
        ValidationResult result;
        
        result = validateName(name);
        if (!result.isValid()) return result;
        
        result = validateEmail(email);
        if (!result.isValid()) return result;
        
        result = validateCourse(course);
        if (!result.isValid()) return result;
        
        result = validatePhone(phone);
        if (!result.isValid()) return result;
        
        result = validateAddress(address);
        if (!result.isValid()) return result;
        
        return ValidationResult.success();
    }
    
    /**
     * Sanitizes a string input
     * Removes leading/trailing whitespace and prevents SQL injection characters
     * 
     * @param input The input string to sanitize
     * @return String Sanitized string
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        
        // Remove leading/trailing whitespace
        String sanitized = input.trim();
        
        // Remove potential SQL injection characters
        sanitized = sanitized.replaceAll("['\";\\-\\-]", "");
        
        return sanitized;
    }
    
    /**
     * Nested class to hold validation result
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        
        /**
         * Creates a successful validation result
         */
        private ValidationResult() {
            this.valid = true;
            this.errorMessage = null;
        }
        
        /**
         * Creates a failed validation result
         * 
         * @param errorMessage The error message
         */
        private ValidationResult(String errorMessage) {
            this.valid = false;
            this.errorMessage = errorMessage;
        }
        
        /**
         * Creates a successful result
         * 
         * @return ValidationResult Successful result
         */
        public static ValidationResult success() {
            return new ValidationResult();
        }
        
        /**
         * Creates a failed result
         * 
         * @param errorMessage The error message
         * @return ValidationResult Failed result
         */
        public static ValidationResult failure(String errorMessage) {
            return new ValidationResult(errorMessage);
        }
        
        /**
         * Checks if validation was successful
         * 
         * @return boolean True if valid
         */
        public boolean isValid() {
            return valid;
        }
        
        /**
         * Gets the error message if validation failed
         * 
         * @return String Error message, or null if valid
         */
        public String getErrorMessage() {
            return errorMessage;
        }
        
        /**
         * Gets the error message or a default message if valid
         * 
         * @param defaultMessage Default message to return if valid
         * @return String Error message or default
         */
        public String getErrorMessageOrDefault(String defaultMessage) {
            return errorMessage != null ? errorMessage : defaultMessage;
        }
        
        @Override
        public String toString() {
            return valid ? "Validation successful" : "Validation failed: " + errorMessage;
        }
    }
}

