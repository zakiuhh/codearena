package com.codearena.util;

/**
 * Formatting helpers demonstrating overloaded methods (Chapter 6),
 * arithmetic conversions (Chapter 2), and StringBuilder text assembly (Chapter 10).
 */
public final class FormatUtils {

    private FormatUtils() {
    }

    public static String formatScore(int score) {
        long value = score;
        boolean negative = value < 0;
        if (negative) {
            value = -value;
        }

        String digits = String.valueOf(value);
        StringBuilder sb = new StringBuilder();
        int count = 0;

        for (int i = digits.length() - 1; i >= 0; i--) {
            if (count > 0 && count % 3 == 0) {
                sb.insert(0, ',');
            }
            sb.insert(0, digits.charAt(i));
            count++;
        }

        return (negative ? "-" : "") + sb.toString();
    }

    public static String formatScore(int score, String suffix) {
        return formatScore(score) + " " + suffix;
    }

    /**
     * Formats seconds into MM:SS digital clock layout using integer division and remainder.
     */
    public static String formatClock(int totalSeconds) {
        int clamped = Math.max(0, totalSeconds);
        int minutes = clamped / 60;
        int seconds = clamped % 60;
        StringBuilder sb = new StringBuilder(5);
        if (minutes < 10) {
            sb.append('0');
        }
        sb.append(minutes).append(':');
        if (seconds < 10) {
            sb.append('0');
        }
        sb.append(seconds);
        return sb.toString();
    }

    public static String computeInitials(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "CA";
        }
        String clean = username.trim().toUpperCase();
        String[] parts = clean.split("[_.\\s]+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            char first = parts[0].charAt(0);
            char second = parts[1].charAt(0);
            return "" + first + second;
        }
        if (clean.length() >= 2) {
            return clean.substring(0, 2);
        }
        return clean.substring(0, 1);
    }

    public static String escapeCsv(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\\", "\\\\")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\r", "\\n")
                .replace("|", "\\p");
    }

    public static String unescapeCsv(String escaped) {
        if (escaped == null || escaped.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(escaped.length());
        int i = 0;
        while (i < escaped.length()) {
            char ch = escaped.charAt(i);
            if (ch == '\\' && i + 1 < escaped.length()) {
                char next = escaped.charAt(i + 1);
                switch (next) {
                    case 'n':
                        sb.append('\n');
                        i += 2;
                        continue;
                    case 'p':
                        sb.append('|');
                        i += 2;
                        continue;
                    case '\\':
                        sb.append('\\');
                        i += 2;
                        continue;
                    default:
                        break;
                }
            }
            sb.append(ch);
            i++;
        }
        return sb.toString();
    }
}
