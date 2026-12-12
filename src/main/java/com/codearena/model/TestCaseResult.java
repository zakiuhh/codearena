package com.codearena.model;

/**
 * Execution outcome for a single test case run.
 */
public class TestCaseResult {

    private final int index;
    private final boolean sample;
    private final boolean passed;
    private final String input;
    private final String expectedOutput;
    private final String actualOutput;
    private final long elapsedMs;

    public TestCaseResult(int index, boolean sample, boolean passed,
                          String input, String expectedOutput, String actualOutput, long elapsedMs) {
        this.index = index;
        this.sample = sample;
        this.passed = passed;
        this.input = input == null ? "" : input;
        this.expectedOutput = expectedOutput == null ? "" : expectedOutput;
        this.actualOutput = actualOutput == null ? "" : actualOutput;
        this.elapsedMs = elapsedMs;
    }

    public int getIndex() {
        return index;
    }

    public boolean isSample() {
        return sample;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getInput() {
        return input;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }

    public String getActualOutput() {
        return actualOutput;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }
}
