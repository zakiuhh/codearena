package com.codearena.model;

import java.util.List;

/**
 * Standard algorithmic stdin/stdout challenge subclass (Chapter 11: Inheritance & Polymorphism).
 */
public class AlgorithmChallenge extends Challenge {

    public AlgorithmChallenge(String title, String difficulty, String description) {
        super(title, difficulty, description);
    }

    public AlgorithmChallenge(int id, String title, String difficulty, String description,
                              String[] hints, List<TestCase> testCases) {
        super(id, title, difficulty, description, hints, testCases);
    }

    @Override
    public String getChallengeType() {
        return "Algorithm";
    }

    @Override
    public EvaluationResult evaluate(String language, String code, boolean sampleOnly, int hintsUsed) {
        if (code == null || code.trim().isEmpty()) {
            return new EvaluationResult(
                    EvaluationResult.Verdict.CODE_EMPTY,
                    new TestCaseResult[0],
                    "Type a solution before pressing Run or Submit.",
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
        int net = calculateScore(hintsUsed);
        return new EvaluationResult(
                EvaluationResult.Verdict.PASSED,
                new TestCaseResult[0],
                "Ready for process execution.",
                0,
                base,
                penalty,
                net,
                false,
                1,
                sampleOnly
        );
    }
}
