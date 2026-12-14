package com.interviewhub.exceptions;

/**
 * Custom checked exception thrown when student profile data is invalid or incomplete.
 */
public class InvalidStudentException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidStudentException(String message) {
        super(message);
    }

    public InvalidStudentException(String message, Throwable cause) {
        super(message, cause);
    }
}
