package com.codearena.model;

import com.codearena.util.FormatUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Student feedback entry persisted locally to CSV (Chapters 9, 12, 13).
 */
public class FeedbackEntry implements Exportable {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String username;
    private final int rating;
    private final String comment;
    private final String timestamp;

    public FeedbackEntry(String username, int rating, String comment) {
        this(username, rating, comment, LocalDateTime.now().format(TS_FMT));
    }

    public FeedbackEntry(String username, int rating, String comment, String timestamp) {
        this.username = username == null ? "anonymous" : username;
        this.rating = Math.max(1, Math.min(5, rating));
        this.comment = comment == null ? "" : comment.trim();
        this.timestamp = (timestamp == null || timestamp.isEmpty()) ? LocalDateTime.now().format(TS_FMT) : timestamp;
    }

    public String getUsername() {
        return username;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String toCsvRow() {
        return FormatUtils.escapeCsv(username) + "|"
                + rating + "|"
                + FormatUtils.escapeCsv(comment) + "|"
                + FormatUtils.escapeCsv(timestamp);
    }

    @Override
    public String toFormattedReport() {
        return "[" + rating + "/5] " + username + " (" + timestamp + "): " + comment;
    }
}
