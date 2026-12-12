package com.codearena.util;

/**
 * Application-wide immutable constants (Chapter 2: Elementary Programming).
 * Stores stage dimensions, scoring multipliers, timing limits, and design tokens.
 */
public final class Constants {

    private Constants() {
    }


    // Window & Viewport Dimensions (Fixed / Default Stage Resolution)
    public static final int WINDOW_WIDTH = 1920;
    public static final int WINDOW_HEIGHT = 1080;

    // Scoring & Progression Constants
    public static final int EASY_POINTS = 100;
    public static final int MEDIUM_POINTS = 200;
    public static final int HARD_POINTS = 300;
    public static final int MIN_KEPT_PERCENT = 50;
    public static final int MAX_HINTS = 3;
    public static final double HINT_PENALTY_RATIO = 0.16;
    public static final int STREAK_FOR_LEVEL_UP = 3;
    public static final int CONTEST_DURATION_SECONDS = 1800; // 30 minutes
    public static final int EXECUTION_TIMEOUT_SECONDS = 5;
    public static final double DEBUG_BONUS_MULTIPLIER = 1.25;

    // Supported Languages & Difficulty Tags (Chapter 7: 1D Arrays)
    public static final String[] SUPPORTED_LANGUAGES = {"Python", "Java", "C++"};
    public static final String[] DIFFICULTY_TAGS = {"Easy", "Medium", "Hard"};

    // Application data paths
    public static final String DATA_DIR = AppPaths.getDataDirectory().getPath();
    public static final String USERS_FILE = AppPaths.getUsersFile().getPath();
    public static final String PROBLEMS_FILE = AppPaths.getProblemsFile().getPath();
    public static final String SUBMISSIONS_FILE = AppPaths.getSubmissionsFile().getPath();
    public static final String FEEDBACK_FILE = AppPaths.getFeedbackFile().getPath();

    // Daylight Arena Color Hex Tokens
    public static final String COLOR_PAPER = "#F4F6FB";
    public static final String COLOR_SURFACE = "#FFFFFF";
    public static final String COLOR_LINE = "#E2E6F0";
    public static final String COLOR_INK = "#14182B";
    public static final String COLOR_MUTED = "#5B6178";
    public static final String COLOR_VIOLET = "#4A3FE8";
    public static final String COLOR_VIOLET_TINT = "#ECEAFF";
    public static final String COLOR_LIME = "#C6F432";

    public static final String COLOR_GREEN_BG = "#DDF5E8";
    public static final String COLOR_GREEN_FG = "#0B6B43";
    public static final String COLOR_RED_BG = "#FDE7E5";
    public static final String COLOR_RED_FG = "#B91C1C";
    public static final String COLOR_FAILED_BOX_BG = "#FDF3F2";
    public static final String COLOR_AMBER_BG = "#FFF0D6";
    public static final String COLOR_AMBER_FG = "#8A4B00";
    public static final String COLOR_BLUE_BG = "#E3ECFF";
    public static final String COLOR_BLUE_FG = "#1E40AF";
    public static final String COLOR_NEUTRAL_BG = "#EEF1F7";
}
