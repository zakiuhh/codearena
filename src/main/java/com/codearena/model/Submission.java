package com.codearena.model;

import com.codearena.util.FormatUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Models a code submission associating a UserAccount with a Challenge (Chapters 9, 10, 13).
 */
public class Submission implements Exportable {

    private static int nextSubmissionId = 1;
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int submissionId;
    private final String username;
    private final int challengeId;
    private final String challengeTitle;
    private final String language;
    private final EvaluationResult.Verdict verdict;
    private final int pointsAwarded;
    private final long executionTimeMs;
    private final String timestamp;

    public Submission(String username, Challenge challenge, String language,
                      EvaluationResult.Verdict verdict, int pointsAwarded, long executionTimeMs) {
        this(nextSubmissionId++, username, challenge.getId(), challenge.getTitle(),
                language, verdict, pointsAwarded, executionTimeMs, LocalDateTime.now().format(TS_FMT));
    }

    public Submission(int submissionId, String username, int challengeId, String challengeTitle,
                      String language, EvaluationResult.Verdict verdict, int pointsAwarded,
                      long executionTimeMs, String timestamp) {
        if (submissionId >= nextSubmissionId) {
            nextSubmissionId = submissionId + 1;
        }
        this.submissionId = submissionId;
        this.username = username;
        this.challengeId = challengeId;
        this.challengeTitle = challengeTitle;
        this.language = language;
        this.verdict = verdict;
        this.pointsAwarded = pointsAwarded;
        this.executionTimeMs = executionTimeMs;
        this.timestamp = (timestamp == null || timestamp.isEmpty()) ? LocalDateTime.now().format(TS_FMT) : timestamp;
    }

    public int getSubmissionId() {
        return submissionId;
    }

    public String getUsername() {
        return username;
    }

    public int getChallengeId() {
        return challengeId;
    }

    public String getChallengeTitle() {
        return challengeTitle;
    }

    public String getLanguage() {
        return language;
    }

    public EvaluationResult.Verdict getVerdict() {
        return verdict;
    }

    public int getPointsAwarded() {
        return pointsAwarded;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getShortVerdictLabel() {
        if (verdict == EvaluationResult.Verdict.TIME_LIMIT_EXCEEDED) {
            return "TIME LIMIT";
        }
        return verdict.getDisplayLabel();
    }

    @Override
    public String toCsvRow() {
        return submissionId + "|"
                + FormatUtils.escapeCsv(username) + "|"
                + challengeId + "|"
                + FormatUtils.escapeCsv(challengeTitle) + "|"
                + FormatUtils.escapeCsv(language) + "|"
                + verdict.name() + "|"
                + pointsAwarded + "|"
                + executionTimeMs + "|"
                + FormatUtils.escapeCsv(timestamp);
    }

    @Override
    public String toFormattedReport() {
        return "[" + getShortVerdictLabel() + "] " + challengeTitle + " (" + language + ", " + executionTimeMs + " ms)";
    }

    @Override
    public String toString() {
        return timestamp + " | " + getShortVerdictLabel() + " | " + challengeTitle + " (" + language + ")";
    }
}
