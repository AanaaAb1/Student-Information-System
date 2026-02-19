package com.sis.shared;

/**
 * Custom Exception Classes for Student Information System
 * Provides specific exception types for different error scenarios.
 * These exceptions are used to communicate detailed error information
 * from server to client over RMI.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class Exceptions {
    
    /**
     * Base exception class for all SIS-related exceptions
     * Provides common functionality for all custom exceptions
     */
    public static abstract class SISException extends Exception {
        private static final long serialVersionUID = 1L;
        
        protected String errorCode;
        protected String details;
        
        /**
         * Creates a new SIS exception with message
         * 
         * @param message Error message
         */
        public SISException(String message) {
            super(message);
        }
        
        /**
         * Creates a new SIS exception with message and cause
         * 
         * @param message Error message
         * @param cause The underlying cause
         */
        public SISException(String message, Throwable cause) {
            super(message, cause);
        }
        
        /**
         * Gets the error code
         * 
         * @return String Error code
         */
        public String getErrorCode() {
            return errorCode;
        }
        
        /**
         * Gets error details
         * 
         * @return String Error details
         */
        public String getDetails() {
            return details;
        }
    }
    
    /**
     * Exception thrown when a requested student is not found
     * This typically occurs when attempting operations on non-existent student IDs
     */
    public static class StudentNotFoundException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new StudentNotFoundException
         * 
         * @param studentId The ID that was not found
         */
        public StudentNotFoundException(int studentId) {
            super("Student with ID " + studentId + " not found");
            this.errorCode = "STUDENT_NOT_FOUND";
            this.details = "No student exists with ID: " + studentId;
        }
        
        /**
         * Creates a new StudentNotFoundException with custom message
         * 
         * @param message Custom error message
         */
        public StudentNotFoundException(String message) {
            super(message);
            this.errorCode = "STUDENT_NOT_FOUND";
            this.details = message;
        }
        
        /**
         * Creates a new StudentNotFoundException with message and cause
         * 
         * @param message Error message
         * @param cause The underlying cause
         */
        public StudentNotFoundException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "STUDENT_NOT_FOUND";
            this.details = message;
        }
    }
    
    /**
     * Exception thrown when attempting to add a student that already exists
     * Typically occurs when a student with the same email tries to register
     */
    public static class StudentAlreadyExistsException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new StudentAlreadyExistsException
         * 
         * @param email The email that already exists
         */
        public StudentAlreadyExistsException(String email) {
            super("Student with email " + email + " already exists");
            this.errorCode = "STUDENT_EXISTS";
            this.details = "A student with email '" + email + "' is already registered";
        }
        
        /**
         * Creates a new StudentAlreadyExistsException with custom message
         * 
         * @param message Custom error message
         */
        public StudentAlreadyExistsException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "STUDENT_EXISTS";
            this.details = message;
        }
    }
    
    /**
     * Exception thrown when student data validation fails
     * This includes invalid email formats, missing required fields, etc.
     */
    public static class InvalidStudentException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new InvalidStudentException
         * 
         * @param fieldName The name of the invalid field
         * @param reason The reason for validation failure
         */
        public InvalidStudentException(String fieldName, String reason) {
            super("Invalid student data: " + fieldName + " - " + reason);
            this.errorCode = "INVALID_STUDENT";
            this.details = "Field: " + fieldName + ", Reason: " + reason;
        }
        
        /**
         * Creates a new InvalidStudentException with general message
         * 
         * @param message General validation error message
         */
        public InvalidStudentException(String message) {
            super(message);
            this.errorCode = "INVALID_STUDENT";
            this.details = message;
        }
        
        /**
         * Creates a new InvalidStudentException with all details
         * 
         * @param message Error message
         * @param errorCode Specific error code
         * @param details Detailed error information
         */
        public InvalidStudentException(String message, String errorCode, String details) {
            super(message);
            this.errorCode = errorCode;
            this.details = details;
        }
    }
    
    /**
     * Exception thrown when authentication fails
     * This includes invalid credentials, expired sessions, etc.
     */
    public static class AuthenticationException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new AuthenticationException
         * 
         * @param username The username that failed authentication
         */
        public AuthenticationException(String username) {
            super("Authentication failed for user: " + username);
            this.errorCode = "AUTH_FAILED";
            this.details = "Invalid credentials for user: " + username;
        }
        
        /**
         * Creates a new AuthenticationException with custom message
         * 
         * @param message Custom error message
         */
        public AuthenticationException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "AUTH_FAILED";
            this.details = message;
        }
    }
    
    /**
     * Exception thrown when database operations fail
     * This includes connection issues, query errors, etc.
     */
    public static class DatabaseException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new DatabaseException
         * 
         * @param operation The database operation that failed
         * @param error The error message
         */
        public DatabaseException(String operation, String error) {
            super("Database operation failed: " + operation + " - " + error);
            this.errorCode = "DB_ERROR";
            this.details = "Operation: " + operation + ", Error: " + error;
        }
        
        /**
         * Creates a new DatabaseException with cause
         * 
         * @param message Error message
         * @param cause The underlying cause
         */
        public DatabaseException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "DB_ERROR";
            this.details = message;
        }
    }
    
    /**
     * Exception thrown when RMI connection fails
     * This includes registry lookup failures, network issues, etc.
     */
    public static class ServiceException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new ServiceException
         * 
         * @param serviceName The name of the service that failed
         * @param error The error message
         */
        public ServiceException(String serviceName, String error) {
            super("Service error: " + serviceName + " - " + error);
            this.errorCode = "SERVICE_ERROR";
            this.details = "Service: " + serviceName + ", Error: " + error;
        }
        
        /**
         * Creates a new ServiceException with cause
         * 
         * @param message Error message
         * @param cause The underlying cause
         */
        public ServiceException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "SERVICE_ERROR";
            this.details = message;
        }
    }
    
    /**
     * Exception thrown when authorization fails
     * This occurs when a user tries to perform an action they don't have permission for
     */
    public static class AuthorizationException extends SISException {
        private static final long serialVersionUID = 1L;
        
        /**
         * Creates a new AuthorizationException
         * 
         * @param user The username that lacks authorization
         * @param action The action that was attempted
         */
        public AuthorizationException(String user, String action) {
            super("Authorization failed for user: " + user + " to perform action: " + action);
            this.errorCode = "AUTHZ_FAILED";
            this.details = "User: " + user + ", Action: " + action;
        }
        
        /**
         * Creates a new AuthorizationException with custom message
         * 
         * @param message Custom error message
         */
        public AuthorizationException(String message) {
            super(message);
            this.errorCode = "AUTHZ_FAILED";
            this.details = message;
        }
    }
}

