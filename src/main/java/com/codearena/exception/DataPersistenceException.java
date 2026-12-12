package com.codearena.exception;

/**
 * Thrown when reading or writing local CSV/text persistence files fails (Chapter 12).
 */
public class DataPersistenceException extends Exception {

    private final String filePath;

    public DataPersistenceException(String filePath, String message) {
        super(message);
        this.filePath = filePath;
    }

    public DataPersistenceException(String filePath, String message, Throwable cause) {
        super(message, cause);
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}
