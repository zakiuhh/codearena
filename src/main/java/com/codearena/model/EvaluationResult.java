package com.codearena.model;

/**
 * Complete evaluation result of a Run or Submit execution.
 */
public class EvaluationResult {

    public enum Verdict {
        ACCEPTED("ACCEPTED"),
        PASSED("PASSED"),
        FAILED("FAILED"),
        COMPILATION_ERROR("COMPILATION ERROR"),
        RUNTIME_ERROR("RUNTIME ERROR"),
        TIME_LIMIT_EXCEEDED("TIME LIMIT EXCEEDED"),
        CODE_EMPTY("Code is empty");

        private final String displayLabel;

        Verdict(String displayLabel) {
            this.displayLabel = displayLabel;
        }

        public String getDisplayLabel() {
            return displayLabel;
        }
    }

    private final Verdict verdict;
    private final TestCaseResult[] testResults;
    private final String diagnosticMessage;
    private final long totalElapsedMs;
    private final int basePoints;
    private final int hintsUsed;
    private final int hintPenalty;
    private final int earnedPoints;
    private final boolean leveledUp;
    private final int newLevel;
    private final boolean sampleRun;
    private final int caseNumber;
    private final int totalCases;

    public EvaluationResult(Verdict verdict,
                            TestCaseResult[] testResults,
                            String diagnosticMessage,
                            long totalElapsedMs,
                            int basePoints,
                            int hintPenalty,
                            int earnedPoints,
                            boolean leveledUp,
                            int newLevel,
                            boolean sampleRun) {
        this(verdict, testResults, diagnosticMessage, totalElapsedMs,
                basePoints, 0, hintPenalty, earnedPoints, leveledUp, newLevel, sampleRun, 1, 1);
    }

    public EvaluationResult(Verdict verdict,
                            TestCaseResult[] testResults,
                            String diagnosticMessage,
                            long totalElapsedMs,
                            int basePoints,
                            int hintsUsed,
                            int hintPenalty,
                            int earnedPoints,
                            boolean leveledUp,
                            int newLevel,
                            boolean sampleRun) {
        this(verdict, testResults, diagnosticMessage, totalElapsedMs,
                basePoints, hintsUsed, hintPenalty, earnedPoints, leveledUp, newLevel, sampleRun, 1, 1);
    }

    public EvaluationResult(Verdict verdict,
                            TestCaseResult[] testResults,
                            String diagnosticMessage,
                            long totalElapsedMs,
                            int basePoints,
                            int hintsUsed,
                            int hintPenalty,
                            int earnedPoints,
                            boolean leveledUp,
                            int newLevel,
                            boolean sampleRun,
                            int caseNumber,
                            int totalCases) {
        this.verdict = verdict;
        this.testResults = testResults == null ? new TestCaseResult[0] : testResults;
        this.diagnosticMessage = diagnosticMessage == null ? "" : diagnosticMessage;
        this.totalElapsedMs = totalElapsedMs;
        this.basePoints = basePoints;
        this.hintsUsed = Math.max(0, hintsUsed);
        this.hintPenalty = hintPenalty;
        this.earnedPoints = earnedPoints;
        this.leveledUp = leveledUp;
        this.newLevel = newLevel;
        this.sampleRun = sampleRun;
        this.caseNumber = Math.max(1, caseNumber);
        this.totalCases = Math.max(1, totalCases);
    }

    public int getCaseNumber() {
        return caseNumber;
    }

    public int getTotalCases() {
        return totalCases;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public TestCaseResult[] getTestResults() {
        return testResults;
    }

    public String getDiagnosticMessage() {
        return diagnosticMessage;
    }

    public long getTotalElapsedMs() {
        return totalElapsedMs;
    }

    public int getBasePoints() {
        return basePoints;
    }

    public int getHintPenalty() {
        return hintPenalty;
    }

    public int getEarnedPoints() {
        return earnedPoints;
    }

    public boolean isLeveledUp() {
        return leveledUp;
    }

    public int getNewLevel() {
        return newLevel;
    }

    public boolean isSampleRun() {
        return sampleRun;
    }
}
