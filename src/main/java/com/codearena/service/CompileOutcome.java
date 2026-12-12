package com.codearena.service;

/**
 * Result of a compiler invocation (Chapter 9: classes and objects).
 */
public class CompileOutcome {

    private final boolean success;
    private final String message;
    private final long elapsedMs;

    public CompileOutcome(boolean success, String message, long elapsedMs) {
        this.success = success;
        this.message = message == null ? "" : message;
        this.elapsedMs = elapsedMs;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }
}
