package com.codearena.service;

import com.codearena.model.Challenge;
import com.codearena.model.Competitor;
import com.codearena.util.Constants;

/**
 * Scoring, rank-tier, and progression calculation helpers (Chapters 2, 3, 6).
 * Demonstrates overloaded calculateScore methods and arithmetic precedence.
 */
public final class ScoreCalculator {

    private ScoreCalculator() {
    }

    public static int calculateScore(int basePoints) {
        return Math.max(0, basePoints);
    }

    public static int calculateScore(int basePoints, int hintsUsed) {
        if (hintsUsed <= 0) {
            return Math.max(0, basePoints);
        }
        int floor = (basePoints * Constants.MIN_KEPT_PERCENT) / 100;
        int firstPenalty = (int) Math.floor(basePoints * Constants.HINT_PENALTY_RATIO);
        int extraPenalty = (int) Math.ceil(basePoints * 0.17) * Math.max(0, hintsUsed - 1);
        int totalPenalty = firstPenalty + extraPenalty;
        return Math.max(floor, basePoints - totalPenalty);
    }

    public static int calculateScore(int basePoints, int hintsUsed, double multiplier) {
        int afterHints = calculateScore(basePoints, hintsUsed);
        return (int) Math.round(afterHints * Math.max(0.5, multiplier));
    }

    public static String getRankTier(int score, int level) {
        if (level >= 4 || score >= 3000) {
            return "Grandmaster";
        } else if (level == 3 || score >= 1800) {
            return "Gold Challenger";
        } else if (level == 2 || score >= 900) {
            return "Silver Coder";
        } else {
            return "Bronze Novice";
        }
    }

    public static double computeStreakProgress(Competitor competitor) {
        if (competitor == null) {
            return 0.0;
        }
        return Math.min(1.0, (double) competitor.getStreak() / Constants.STREAK_FOR_LEVEL_UP);
    }

    public static double computeSolvedProgress(int solved, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.min(1.0, (double) solved / total);
    }

    public static int computePenaltyForChallenge(Challenge challenge, int hintsUsed) {
        if (challenge == null) {
            return 0;
        }
        return challenge.calculateHintPenalty(challenge.getMaxPoints(), hintsUsed);
    }
}
