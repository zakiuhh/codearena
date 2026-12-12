package com.codearena.model;

import com.codearena.util.FormatUtils;

/**
 * Administrator account subclass with problem bank & feedback moderation privileges (Chapter 11).
 */
public class Admin extends UserAccount {

    private final String department;

    public Admin(String username, String passwordHash) {
        this(username, passwordHash, "Platform Administration");
    }

    public Admin(String username, String passwordHash, String department) {
        super(username, passwordHash);
        this.department = department;
    }

    public Admin(int userId, String username, String passwordHash, String createdDate, String department) {
        super(userId, username, passwordHash, createdDate);
        this.department = (department == null || department.isEmpty()) ? "Platform Administration" : department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleName() {
        return "Admin";
    }

    @Override
    public boolean canManageProblems() {
        return true;
    }

    @Override
    public String toCsvRow() {
        return super.toCsvRow() + "|" + FormatUtils.escapeCsv(department);
    }

    @Override
    public String toFormattedReport() {
        return "Admin[" + username + ", dept=" + department + "]";
    }
}
