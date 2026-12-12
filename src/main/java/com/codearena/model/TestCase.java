package com.codearena.model;

/**
 * Dependent test case owned by a Challenge via Composition (Chapters 9, 10, 13).
 */
public class TestCase implements Cloneable {

    private String input;
    private String expectedOutput;
    private boolean sample;

    public TestCase(String input, String expectedOutput) {
        this(input, expectedOutput, false);
    }

    public TestCase(String input, String expectedOutput, boolean sample) {
        this.input = input == null ? "" : input;
        this.expectedOutput = expectedOutput == null ? "" : expectedOutput;
        this.sample = sample;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input == null ? "" : input;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }

    public void setExpectedOutput(String expectedOutput) {
        this.expectedOutput = expectedOutput == null ? "" : expectedOutput;
    }

    public boolean isSample() {
        return sample;
    }

    public void setSample(boolean sample) {
        this.sample = sample;
    }

    @Override
    public TestCase clone() {
        try {
            return (TestCase) super.clone();
        } catch (CloneNotSupportedException ex) {
            return new TestCase(this.input, this.expectedOutput, this.sample);
        }
    }

    @Override
    public String toString() {
        return (sample ? "[Sample] " : "[Hidden] ") + input.replace("\n", " ") + " -> " + expectedOutput.replace("\n", " ");
    }
}
