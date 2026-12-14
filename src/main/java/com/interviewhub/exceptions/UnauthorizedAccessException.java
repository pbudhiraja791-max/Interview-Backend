package com.interviewhub.exceptions;

/**
 * Custom checked exception thrown when a user attempts an action without required privileges.
 */
public class UnauthorizedAccessException extends Exception {

    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(String message) {
        super(message);
    }

    public UnauthorizedAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
