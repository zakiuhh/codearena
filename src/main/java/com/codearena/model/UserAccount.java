package com.codearena.model;

import com.codearena.util.FormatUtils;

import java.time.LocalDate;

/**
 * Abstract-role superclass for CodeArena user accounts (Chapters 9, 10, 11, 13).
 * Extended by Competitor and Admin.
 */
public class UserAccount implements Exportable, Cloneable {

    private static int nextUserId = 1;

    protected final int userId;
    protected final String createdDate;
    protected String username;
    protected String passwordHash;

    public UserAccount(String username, String passwordHash) {
        this(nextUserId++, username, passwordHash, LocalDate.now().toString());
    }

    public UserAccount(int userId, String username, String passwordHash, String createdDate) {
        if (userId >= nextUserId) {
            nextUserId = userId + 1;
        }
        this.userId = userId;
        this.username = username == null ? "" : username.trim();
        this.passwordHash = passwordHash == null ? "" : passwordHash;
        this.createdDate = (createdDate == null || createdDate.isEmpty()) ? LocalDate.now().toString() : createdDate;
    }

    public static synchronized int peekNextUserId() {
        return nextUserId;
    }

    public int getUserId() {
        return userId;
    }

    public final String getCreatedDate() {
        return createdDate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username.trim();
        }
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getInitials() {
        return FormatUtils.computeInitials(username);
    }

    public String getRoleName() {
        return "User";
    }

    public boolean canManageProblems() {
        return false;
    }

    @Override
    public String toCsvRow() {
        return userId + "|" + getRoleName() + "|" + FormatUtils.escapeCsv(username) + "|"
                + FormatUtils.escapeCsv(passwordHash) + "|" + FormatUtils.escapeCsv(createdDate);
    }

    @Override
    public String toFormattedReport() {
        return "UserAccount[" + userId + ", " + username + ", role=" + getRoleName() + "]";
    }

    @Override
    public UserAccount clone() {
        try {
            return (UserAccount) super.clone();
        } catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof UserAccount)) {
            return false;
        }
        UserAccount other = (UserAccount) obj;
        if (this.username == null || other.username == null) {
            return this.username == other.username;
        }
        return this.username.equalsIgnoreCase(other.username);
    }

    @Override
    public int hashCode() {
        if (username == null) {
            return 0;
        }
        return username.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return username + " (" + getRoleName() + ")";
    }
}
