package com.interviewhub.exceptions;

/**
 * Custom checked exception thrown when an evaluation score is outside the valid 0.00–100.00 range.
 */
public class InvalidScoreException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidScoreException(String message) {
        super(message);
    }

    public InvalidScoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
