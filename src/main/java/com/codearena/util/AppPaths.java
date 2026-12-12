
package com.codearena.util;

import java.io.File;

/**
 * Centralized application paths.
 *
 * Development mode:
 * Uses the project's local data directory.
 *
 * Packaged mode:
 * Uses the current Windows user's AppData directory.
 */
public final class AppPaths {

    private static final String APP_NAME = "CodeArena";

    private AppPaths() {
    }

    /**
     * Returns true when running the packaged application.
     */
    public static boolean isPackaged() {
        return Boolean.getBoolean("codearena.packaged");
    }

    /**
     * Returns the per-user CodeArena directory under %APPDATA%, or a local
     * project directory in development mode.
     */
    private static File getAppDirectory() {

        if (!isPackaged()) {
            return new File(".");
        }

        String appData = System.getenv("APPDATA");

        File baseDirectory;

        if (appData != null && !appData.isBlank()) {
            baseDirectory = new File(appData);
        } else {
            baseDirectory = new File(
                System.getProperty("user.home"),
                "AppData" + File.separator + "Roaming"
            );
        }

        return new File(baseDirectory, APP_NAME);
    }

    /**
     * Returns the directory where application data is stored.
     */
    public static File getDataDirectory() {

        if (!isPackaged()) {
            return new File("data");
        }

        return new File(getAppDirectory(), "data");
    }

    /**
     * Returns a writable per-user directory where users can place portable
     * Python, C++, or Java toolchains for this installation.
     * In development mode this is the project's tools directory.
     */
    public static File getToolsDirectory() {

        if (!isPackaged()) {
            return new File("tools");
        }

        return new File(getAppDirectory(), "tools");
    }

    /**
     * Returns the users CSV file.
     */
    public static File getUsersFile() {
        return new File(getDataDirectory(), "users.csv");
    }

    /**
     * Returns the challenges CSV file.
     */
    public static File getProblemsFile() {
        return new File(getDataDirectory(), "problems.csv");
    }

    /**
     * Returns the submissions CSV file.
     */
    public static File getSubmissionsFile() {
        return new File(getDataDirectory(), "submissions.csv");
    }

    /**
     * Returns the feedback CSV file.
     */
    public static File getFeedbackFile() {
        return new File(getDataDirectory(), "feedback.csv");
    }

    /**
     * Returns the directory used for temporary code executions.
     */
    public static File getRunsDirectory() {
        return new File(getDataDirectory(), "runs");
    }
}
