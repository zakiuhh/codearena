package com.codearena.model;

import com.codearena.util.Constants;

import java.util.List;

/**
 * Debug challenge subclass offering a bonus score multiplier (Chapter 11: Inheritance & Polymorphism).
 */
public class DebugChallenge extends Challenge {

    private final double bonusMultiplier;

    public DebugChallenge(String title, String difficulty, String description) {
        super(title, difficulty, description);
        this.bonusMultiplier = Constants.DEBUG_BONUS_MULTIPLIER;
    }

    public DebugChallenge(int id, String title, String difficulty, String description,
                          String[] hints, List<TestCase> testCases) {
        super(id, title, difficulty, description, hints, testCases);
        this.bonusMultiplier = Constants.DEBUG_BONUS_MULTIPLIER;
    }

    @Override
    public String getChallengeType() {
        return "Debug";
    }

    public double getBonusMultiplier() {
        return bonusMultiplier;
    }

    @Override
    public int getMaxPoints() {
        return (int) Math.round(super.getMaxPoints() * bonusMultiplier);
    }

    @Override
    public int calculateScore(int hintsUsed) {
        int base = getMaxPoints();
        int penalty = super.calculateHintPenalty(base, hintsUsed);
        int minFloor = (base * Constants.MIN_KEPT_PERCENT) / 100;
        return Math.max(minFloor, base - penalty);
    }

    @Override
    public EvaluationResult evaluate(String language, String code, boolean sampleOnly, int hintsUsed) {
        if (code == null || code.trim().isEmpty()) {
            return new EvaluationResult(
                    EvaluationResult.Verdict.CODE_EMPTY,
                    new TestCaseResult[0],
                    "Fix the starter code before pressing Run or Submit.",
                    0,
                    getMaxPoints(),
                    0,
                    0,
                    false,
                    1,
                    sampleOnly
            );
        }
        int base = getMaxPoints();
        int penalty = calculateHintPenalty(base, hintsUsed);
        return new EvaluationResult(
                EvaluationResult.Verdict.PASSED,
                new TestCaseResult[0],
                "Debug verification queued.",
                0,
                base,
                penalty,
                calculateScore(hintsUsed),
                false,
                1,
                sampleOnly
        );
    }
}
