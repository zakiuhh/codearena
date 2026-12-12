package com.codearena.exception;

/**
 * Thrown when a code submission, problem entry, or user form fails validation (Chapter 12).
 */
public class InvalidSubmissionException extends Exception {

    private final String errorCode;

    public InvalidSubmissionException(String message) {
        this("INVALID_SUBMISSION", message);
    }

    public InvalidSubmissionException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
