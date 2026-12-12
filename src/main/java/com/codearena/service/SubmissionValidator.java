package com.codearena.service;

import com.codearena.exception.InvalidSubmissionException;
import com.codearena.model.Challenge;
import com.codearena.model.TestCase;
import com.codearena.util.Constants;
import com.codearena.util.SecurityUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Input and submission validation service (Chapters 3, 5, 12).
 */
public final class SubmissionValidator {

    private SubmissionValidator() {
    }

    public static void validateCodeSubmission(Challenge challenge, String language, String code, boolean contestTimeUp, boolean isSubmit)
            throws InvalidSubmissionException {
        if (challenge == null) {
            throw new InvalidSubmissionException("NO_PROBLEM", "Select a problem before running or submitting code.");
        }
        if (contestTimeUp && isSubmit) {
            throw new InvalidSubmissionException("TIME_UP", "Time is up. Submit is disabled until you start the timer again.");
        }
        if (!isSupportedLanguage(language)) {
            throw new InvalidSubmissionException("INVALID_LANGUAGE", "Unsupported language: " + language);
        }
        if (code == null || code.trim().isEmpty()) {
            throw new InvalidSubmissionException("CODE_EMPTY", "Type a solution before pressing Run or Submit.");
        }
        if ("Java".equalsIgnoreCase(language) && !code.contains("class")) {
            throw new InvalidSubmissionException("MISSING_CLASS", "Java submissions must define a public class Main with main(String[] args).");
        }
    }

    public static boolean isSupportedLanguage(String language) {
        if (language == null) {
            return false;
        }
        for (String lang : Constants.SUPPORTED_LANGUAGES) {
            if (lang.equalsIgnoreCase(language.trim())) {
                return true;
            }
        }
        return false;
    }

    public static void validateCredentialsForRegister(String username, String password) throws InvalidSubmissionException {
        if (!SecurityUtils.hasValidUsernameLength(username)) {
            throw new InvalidSubmissionException("USERNAME_LENGTH", "Username must be 3 to 20 characters long.");
        }
        if (!SecurityUtils.hasValidUsernameCharacters(username)) {
            throw new InvalidSubmissionException("USERNAME_CHARS", "Username may contain letters, digits, and _ only.");
        }
        if (!SecurityUtils.isValidPassword(password)) {
            throw new InvalidSubmissionException("PASSWORD_LENGTH", "Password must be at least 4 characters.");
        }
    }

    /**
     * First-run administrator validation. Administrator passwords are held to a
     * higher minimum than student accounts so a fresh installation never starts
     * with a weak shared credential.
     */
    public static void validateAdministratorCredentials(String username, String password,
                                                        String confirmation) throws InvalidSubmissionException {
        validateCredentialsForRegister(username, password);
        if (password == null || password.length() < 8) {
            throw new InvalidSubmissionException(
                    "ADMIN_PASSWORD_LENGTH",
                    "Administrator password must be at least 8 characters."
            );
        }
        if (confirmation == null || !password.equals(confirmation)) {
            throw new InvalidSubmissionException(
                    "PASSWORD_MISMATCH",
                    "The password confirmation does not match."
            );
        }
    }

    public static List<TestCase> parseTestCasesBlock(String rawBlock) throws InvalidSubmissionException {
        if (rawBlock == null || rawBlock.trim().isEmpty()) {
            throw new InvalidSubmissionException("EMPTY_TESTS", "Provide at least one test case using === between input and output.");
        }
        String normalized = rawBlock.replace("\r\n", "\n");
        String[] blocks = normalized.split("\\n---\\n");
        List<TestCase> parsed = new ArrayList<>();
        for (int i = 0; i < blocks.length; i++) {
            String block = blocks[i].trim();
            if (block.isEmpty()) {
                continue;
            }
            int sep = block.indexOf("===");
            if (sep < 0) {
                throw new InvalidSubmissionException("BAD_TEST_FORMAT",
                        "Test block #" + (i + 1) + " must separate input and expected output with ===");
            }
            String inPart = block.substring(0, sep).trim();
            String outPart = block.substring(sep + 3).trim();
            if (outPart.isEmpty()) {
                throw new InvalidSubmissionException("EMPTY_EXPECTED",
                        "Test block #" + (i + 1) + " is missing an expected output after ===");
            }
            parsed.add(new TestCase(inPart, outPart, parsed.isEmpty()));
        }
        if (parsed.isEmpty()) {
            throw new InvalidSubmissionException("EMPTY_TESTS", "At least one valid test case block is required.");
        }
        return parsed;
    }
}
