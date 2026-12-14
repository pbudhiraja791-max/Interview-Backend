package com.interviewhub.exceptions;

/**
 * Custom checked exception thrown when a provided email address is blank or malformed.
 */
public class InvalidEmailException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidEmailException(String message) {
        super(message);
    }

    public InvalidEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
