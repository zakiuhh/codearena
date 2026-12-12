package com.codearena.service;

/**
 * Result of running one test case through an external process (Chapter 9: classes and objects).
 */
public class ProcessRunOutcome {

    private final int exitCode;
    private final String stdout;
    private final String stderr;
    private final boolean timedOut;
    private final long elapsedMs;

    public ProcessRunOutcome(int exitCode, String stdout, String stderr, boolean timedOut, long elapsedMs) {
        this.exitCode = exitCode;
        this.stdout = stdout == null ? "" : stdout;
        this.stderr = stderr == null ? "" : stderr;
        this.timedOut = timedOut;
        this.elapsedMs = elapsedMs;
    }

    public int getExitCode() {
        return exitCode;
    }

    public String getStdout() {
        return stdout;
    }

    public String getStderr() {
        return stderr;
    }

    public boolean isTimedOut() {
        return timedOut;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }
}
