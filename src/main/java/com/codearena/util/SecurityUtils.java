package com.codearena.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Cryptographic and credential validation utilities.
 * Passwords are persisted locally as SHA-256 hex digests.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Computes a lowercase SHA-256 hex digest for the provided raw password.
     */
    public static String sha256(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Password input cannot be null.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                String part = Integer.toHexString(0xff & b);
                if (part.length() == 1) {
                    hex.append('0');
                }
                hex.append(part);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable.", ex);
        }
    }

    public static boolean isValidRegistrationUsername(String username) {
        if (username == null) {
            return false;
        }
        return hasValidUsernameLength(username) && hasValidUsernameCharacters(username);
    }

    public static boolean hasValidUsernameLength(String username) {
        if (username == null) {
            return false;
        }
        int len = username.length();
        return len >= 3 && len <= 20;
    }

    public static boolean hasValidUsernameCharacters(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        for (int i = 0; i < username.length(); i++) {
            char ch = username.charAt(i);
            boolean valid = (ch >= 'a' && ch <= 'z')
                    || (ch >= 'A' && ch <= 'Z')
                    || (ch >= '0' && ch <= '9')
                    || ch == '_';
            if (!valid) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }
}
