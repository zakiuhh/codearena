package com.codearena.exception;

/**
 * Thrown when the external language compiler or interpreter (e.g., g++, javac, python)
 * cannot be started on the host system (Chapter 12).
 */
public class CompilerNotFoundException extends Exception {

    private final String executableName;
    private final String languageName;
    private final String verifyCommand;

    public CompilerNotFoundException(String executableName, String languageName, String verifyCommand, Throwable cause) {
        super(executableName + " was not found on PATH for " + languageName + ".", cause);
        this.executableName = executableName;
        this.languageName = languageName;
        this.verifyCommand = verifyCommand;
    }

    public String getExecutableName() {
        return executableName;
    }

    public String getLanguageName() {
        return languageName;
    }

    public String getVerifyCommand() {
        return verifyCommand;
    }
}
