package com.codearena.model;

import com.codearena.util.Constants;
import com.codearena.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Superclass for coding challenges (Chapters 9, 10, 11, 13).
 * Demonstrates Composition (owns one dependent TestCase), 1D arrays (hints[]),
 * static auto-incrementing IDs, overloaded constructors, Comparable, and deep Cloneable.
 */
public abstract class Challenge extends EvaluatableTask
        implements Scorable, Exportable, Comparable<Challenge>, Cloneable {

    private static int nextChallengeId = 1;

    protected String difficulty;
    protected String description;
    protected String[] hints; // Fixed 1D array of 3 hints (Chapter 7)
    protected List<TestCase> testCases; // Composition (Chapter 10)
    protected String pythonTemplate;
    protected String javaTemplate;
    protected String cppTemplate;

    protected Challenge(String title, String difficulty, String description) {
        this(nextChallengeId++, title, difficulty, description,
                new String[]{"", "", ""}, new ArrayList<TestCase>());
    }

    protected Challenge(int id, String title, String difficulty, String description,
                        String[] hints, List<TestCase> testCases) {
        super(id, title);
        if (id >= nextChallengeId) {
            nextChallengeId = id + 1;
        }
        this.difficulty = normalizeDifficulty(difficulty);
        this.description = description == null ? "" : description;
        this.hints = new String[Constants.MAX_HINTS];
        for (int i = 0; i < Constants.MAX_HINTS; i++) {
            this.hints[i] = (hints != null && i < hints.length && hints[i] != null) ? hints[i] : "";
        }
        this.testCases = new ArrayList<>();
        if (testCases != null) {
            // A challenge owns exactly one verification case.
            for (TestCase tc : testCases) {
                if (tc != null) {
                    this.testCases.add(tc.clone());
                    break;
                }
            }
        }
        this.pythonTemplate = "# " + this.title + "\n";
        this.javaTemplate = "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n    }\n}\n";
        this.cppTemplate = "#include <iostream>\nusing namespace std;\n\nint main() {\n    return 0;\n}\n";
    }

    public static synchronized int peekNextId() {
        return nextChallengeId;
    }

    public static synchronized void resetIdCounter(int nextId) {
        nextChallengeId = Math.max(1, nextId);
    }

    public final String normalizeDifficulty(String raw) {
        if (raw == null) {
            return "Easy";
        }
        String trimmed = raw.trim();
        if ("Medium".equalsIgnoreCase(trimmed)) {
            return "Medium";
        } else if ("Hard".equalsIgnoreCase(trimmed)) {
            return "Hard";
        }
        return "Easy";
    }

    public final int getDifficultyRank() {
        switch (difficulty) {
            case "Medium":
                return 2;
            case "Hard":
                return 3;
            default:
                return 1;
        }
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = normalizeDifficulty(difficulty);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
    }

    public String[] getHints() {
        String[] copy = new String[hints.length];
        for (int i = 0; i < hints.length; i++) {
            copy[i] = hints[i];
        }
        return copy;
    }

    public String getHintAt(int index) {
        if (index < 0 || index >= hints.length) {
            return "";
        }
        return hints[index];
    }

    public void setHints(String[] hints) {
        for (int i = 0; i < this.hints.length; i++) {
            this.hints[i] = (hints != null && i < hints.length && hints[i] != null) ? hints[i] : "";
        }
    }

    public List<TestCase> getTestCases() {
        List<TestCase> copies = new ArrayList<>(testCases.size());
        for (TestCase tc : testCases) {
            copies.add(tc.clone());
        }
        return copies;
    }

    public TestCase[] getTestCasesArray() {
        TestCase[] arr = new TestCase[testCases.size()];
        for (int i = 0; i < testCases.size(); i++) {
            arr[i] = testCases.get(i).clone();
        }
        return arr;
    }

    /**
     * The single verification case used by Run and Submit.
     */
    public TestCase getSingleTestCase() {
        return testCases.isEmpty() ? null : testCases.get(0).clone();
    }

    public TestCase getSampleTestCase() {
        for (TestCase tc : testCases) {
            if (tc.isSample()) {
                return tc.clone();
            }
        }
        return getSingleTestCase();
    }

    public void setTestCases(List<TestCase> updated) {
        this.testCases.clear();
        if (updated != null) {
            for (TestCase tc : updated) {
                if (tc != null) {
                    this.testCases.add(tc.clone());
                    break;
                }
            }
        }
    }

    public void addTestCase(String input, String expectedOutput, boolean sample) {
        this.testCases.clear();
        this.testCases.add(new TestCase(input, expectedOutput, sample));
    }

    public String getTemplate(String language) {
        if ("Java".equalsIgnoreCase(language)) {
            return javaTemplate;
        } else if ("C++".equalsIgnoreCase(language)) {
            return cppTemplate;
        }
        return pythonTemplate;
    }

    public void setTemplates(String pythonTemplate, String javaTemplate, String cppTemplate) {
        if (pythonTemplate != null && !pythonTemplate.isEmpty()) {
            this.pythonTemplate = pythonTemplate;
        }
        if (javaTemplate != null && !javaTemplate.isEmpty()) {
            this.javaTemplate = javaTemplate;
        }
        if (cppTemplate != null && !cppTemplate.isEmpty()) {
            this.cppTemplate = cppTemplate;
        }
    }

    public abstract String getChallengeType();

    @Override
    public int getMaxPoints() {
        switch (difficulty) {
            case "Medium":
                return Constants.MEDIUM_POINTS;
            case "Hard":
                return Constants.HARD_POINTS;
            default:
                return Constants.EASY_POINTS;
        }
    }

    @Override
    public int calculateScore(int hintsUsed) {
        int base = getMaxPoints();
        int minFloor = (base * Constants.MIN_KEPT_PERCENT) / 100;
        int penalty = calculateHintPenalty(base, hintsUsed);
        return Math.max(minFloor, base - penalty);
    }

    public int calculateHintPenalty(int basePoints, int hintsUsed) {
        if (hintsUsed <= 0) {
            return 0;
        }
        int clamped = Math.min(Constants.MAX_HINTS, hintsUsed);
        int perHintFirst = (int) Math.floor(basePoints * Constants.HINT_PENALTY_RATIO); // e.g., 16 for 100
        int perHintNext = (int) Math.ceil(basePoints * 0.17); // e.g., 17 for 100
        int totalPenalty = perHintFirst;
        for (int i = 1; i < clamped; i++) {
            totalPenalty += perHintNext;
        }
        int maxAllowedPenalty = basePoints - (basePoints * Constants.MIN_KEPT_PERCENT) / 100;
        return Math.min(maxAllowedPenalty, totalPenalty);
    }

    public String serializeTestCasesBlock() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            if (i > 0) {
                sb.append("\n---\n");
            }
            sb.append(tc.getInput()).append("\n===\n").append(tc.getExpectedOutput());
        }
        return sb.toString();
    }

    @Override
    public String toCsvRow() {
        return id + "|"
                + FormatUtils.escapeCsv(getChallengeType()) + "|"
                + FormatUtils.escapeCsv(title) + "|"
                + FormatUtils.escapeCsv(difficulty) + "|"
                + FormatUtils.escapeCsv(description) + "|"
                + FormatUtils.escapeCsv(hints[0]) + "|"
                + FormatUtils.escapeCsv(hints[1]) + "|"
                + FormatUtils.escapeCsv(hints[2]) + "|"
                + FormatUtils.escapeCsv(serializeTestCasesBlock()) + "|"
                + FormatUtils.escapeCsv(pythonTemplate) + "|"
                + FormatUtils.escapeCsv(javaTemplate) + "|"
                + FormatUtils.escapeCsv(cppTemplate);
    }

    @Override
    public String toFormattedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(difficulty).append("] ").append(title)
          .append(" (").append(getMaxPoints()).append(" pts, ")
          .append(testCases.size()).append(" tests)");
        return sb.toString();
    }

    @Override
    public int compareTo(Challenge other) {
        int rankDiff = Integer.compare(this.getDifficultyRank(), other.getDifficultyRank());
        if (rankDiff != 0) {
            return rankDiff;
        }
        return Integer.compare(this.id, other.id);
    }

    @Override
    public Challenge clone() {
        try {
            Challenge cloned = (Challenge) super.clone();
            cloned.hints = this.getHints();
            cloned.testCases = this.getTestCases(); // Deep copy composed TestCases
            return cloned;
        } catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Challenge)) {
            return false;
        }
        Challenge other = (Challenge) obj;
        if (this.id != other.id) {
            return false;
        }
        if (this.title == null) {
            return other.title == null;
        }
        return this.title.equals(other.title);
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + id;
        result = 31 * result + (title == null ? 0 : title.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return title + " [" + difficulty + ", " + getMaxPoints() + " pts]";
    }
}
