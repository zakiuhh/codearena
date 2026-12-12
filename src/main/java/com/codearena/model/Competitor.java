package com.codearena.model;

import com.codearena.util.ArrayAlgorithms;
import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Student / Competitor subclass tracking scores, levels, streaks, solved problems,
 * and per-language metrics (Chapters 7, 10, 11, 13).
 */
public class Competitor extends UserAccount implements Comparable<Competitor> {

    public enum SortCriteria {
        SCORE,
        ACCURACY,
        SOLVED
    }

    private int score;
    private int level;
    private int streak;
    private int lastAcceptedPoints;
    private int attempts;
    private int accepted;
    private int[] solvedByLanguage; // [0]=Python, [1]=Java, [2]=C++
    private List<Integer> solvedProblemIds;
    private int[] recentMatchScores; // 1D array of earned points history (Chapter 7)

    public Competitor(String username, String passwordHash) {
        super(username, passwordHash);
        this.score = 0;
        this.level = 1;
        this.streak = 0;
        this.lastAcceptedPoints = 0;
        this.attempts = 0;
        this.accepted = 0;
        this.solvedByLanguage = new int[3];
        this.solvedProblemIds = new ArrayList<>();
        this.recentMatchScores = new int[0];
    }

    public Competitor(int userId, String username, String passwordHash, String createdDate,
                      int score, int level, int streak, int lastAcceptedPoints,
                      int attempts, int accepted, int[] solvedByLanguage,
                      List<Integer> solvedProblemIds, int[] recentMatchScores) {
        super(userId, username, passwordHash, createdDate);
        this.score = Math.max(0, score);
        this.level = Math.max(1, level);
        this.streak = Math.max(0, streak);
        this.lastAcceptedPoints = Math.max(0, lastAcceptedPoints);
        this.attempts = Math.max(0, attempts);
        this.accepted = Math.max(0, accepted);
        this.solvedByLanguage = new int[3];
        if (solvedByLanguage != null) {
            for (int i = 0; i < Math.min(3, solvedByLanguage.length); i++) {
                this.solvedByLanguage[i] = Math.max(0, solvedByLanguage[i]);
            }
        }
        this.solvedProblemIds = solvedProblemIds == null ? new ArrayList<>() : new ArrayList<>(solvedProblemIds);
        this.recentMatchScores = recentMatchScores == null ? new int[0] : ArrayAlgorithms.copyArray(recentMatchScores);
    }

    @Override
    public String getRoleName() {
        return "Competitor";
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = Math.max(0, score);
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public int getStreak() {
        return streak;
    }

    public void setStreak(int streak) {
        this.streak = Math.max(0, streak);
    }

    public int getLastAcceptedPoints() {
        return lastAcceptedPoints;
    }

    public void setLastAcceptedPoints(int lastAcceptedPoints) {
        this.lastAcceptedPoints = Math.max(0, lastAcceptedPoints);
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = Math.max(0, attempts);
    }

    public int getAccepted() {
        return accepted;
    }

    public void setAccepted(int accepted) {
        this.accepted = Math.max(0, accepted);
    }

    public int getSolvedCount() {
        return solvedProblemIds.size();
    }

    public int getAccuracyPercent() {
        if (attempts <= 0) {
            return 0;
        }
        return (int) Math.round((accepted * 100.0) / attempts);
    }

    public int[] getSolvedByLanguage() {
        return ArrayAlgorithms.copyArray(solvedByLanguage);
    }

    public int getSolvedForLanguage(String language) {
        int idx = languageIndex(language);
        return idx >= 0 ? solvedByLanguage[idx] : 0;
    }

    public List<Integer> getSolvedProblemIds() {
        return new ArrayList<>(solvedProblemIds);
    }

    public boolean hasSolvedProblem(int problemId) {
        return solvedProblemIds.contains(Integer.valueOf(problemId));
    }

    public int[] getRecentMatchScores() {
        return ArrayAlgorithms.copyArray(recentMatchScores);
    }

    public void recordAttempt(boolean isAccepted, int problemId, String language, int pointsEarned) {
        this.attempts++;
        if (!isAccepted) {
            return;
        }
        this.accepted++;
        this.lastAcceptedPoints = pointsEarned;
        this.score += pointsEarned;
        this.recentMatchScores = ArrayAlgorithms.appendScore(this.recentMatchScores, pointsEarned);

        int idx = languageIndex(language);
        if (idx >= 0) {
            this.solvedByLanguage[idx]++;
        }
        if (!hasSolvedProblem(problemId)) {
            this.solvedProblemIds.add(Integer.valueOf(problemId));
            this.streak++;
        }
    }

    /**
     * Checks whether current streak completes a level-up milestone (3 streak).
     * Returns true if a level up occurred.
     */
    public boolean checkAndApplyLevelUp() {
        if (this.streak >= Constants.STREAK_FOR_LEVEL_UP) {
            this.level++;
            this.streak = 0;
            return true;
        }
        return false;
    }

    public static int languageIndex(String language) {
        if ("Python".equalsIgnoreCase(language)) {
            return 0;
        } else if ("Java".equalsIgnoreCase(language)) {
            return 1;
        } else if ("C++".equalsIgnoreCase(language)) {
            return 2;
        }
        return -1;
    }

    public int compareBy(Competitor other, SortCriteria criteria) {
        int primary;
        switch (criteria) {
            case ACCURACY:
                primary = Integer.compare(other.getAccuracyPercent(), this.getAccuracyPercent());
                break;
            case SOLVED:
                primary = Integer.compare(other.getSolvedCount(), this.getSolvedCount());
                break;
            case SCORE:
            default:
                primary = Integer.compare(other.score, this.score);
                break;
        }
        if (primary != 0) {
            return primary;
        }
        int scoreTie = Integer.compare(other.score, this.score);
        if (scoreTie != 0) {
            return scoreTie;
        }
        return this.username.compareToIgnoreCase(other.username); // Ties broken by name
    }

    @Override
    public int compareTo(Competitor other) {
        return compareBy(other, SortCriteria.SCORE);
    }

    @Override
    public Competitor clone() {
        Competitor cloned = (Competitor) super.clone();
        cloned.solvedByLanguage = ArrayAlgorithms.copyArray(this.solvedByLanguage);
        cloned.solvedProblemIds = new ArrayList<>(this.solvedProblemIds);
        cloned.recentMatchScores = ArrayAlgorithms.copyArray(this.recentMatchScores);
        return cloned;
    }

    @Override
    public String toCsvRow() {
        StringBuilder solvedIdsStr = new StringBuilder();
        for (int i = 0; i < solvedProblemIds.size(); i++) {
            if (i > 0) {
                solvedIdsStr.append(',');
            }
            solvedIdsStr.append(solvedProblemIds.get(i));
        }
        StringBuilder scoresStr = new StringBuilder();
        for (int i = 0; i < recentMatchScores.length; i++) {
            if (i > 0) {
                scoresStr.append(',');
            }
            scoresStr.append(recentMatchScores[i]);
        }
        return super.toCsvRow() + "|"
                + score + "|" + level + "|" + streak + "|" + lastAcceptedPoints + "|"
                + attempts + "|" + accepted + "|"
                + solvedByLanguage[0] + "," + solvedByLanguage[1] + "," + solvedByLanguage[2] + "|"
                + solvedIdsStr + "|" + scoresStr;
    }

    @Override
    public String toFormattedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("CODEARENA PROGRESS REPORT\n");
        sb.append("========================================\n");
        sb.append("Student      : ").append(username).append('\n');
        sb.append("Member Since : ").append(createdDate).append('\n');
        sb.append("Score        : ").append(FormatUtils.formatScore(score)).append(" pts\n");
        sb.append("Level        : ").append(level).append('\n');
        sb.append("Streak       : ").append(streak).append(" / ").append(Constants.STREAK_FOR_LEVEL_UP).append('\n');
        sb.append("Solved       : ").append(getSolvedCount()).append('\n');
        sb.append("Attempts     : ").append(attempts).append('\n');
        sb.append("Accepted     : ").append(accepted).append('\n');
        sb.append("Accuracy     : ").append(getAccuracyPercent()).append("%\n");
        sb.append("Languages    : Python ").append(solvedByLanguage[0])
          .append(" / Java ").append(solvedByLanguage[1])
          .append(" / C++ ").append(solvedByLanguage[2]).append('\n');
        sb.append("========================================\n");
        return sb.toString();
    }
}
