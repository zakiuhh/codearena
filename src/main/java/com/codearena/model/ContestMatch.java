package com.codearena.model;

import com.codearena.util.Constants;

/**
 * Timed contest session associating a UserAccount with an array of contest Challenges (Chapters 7, 9, 10).
 */
public class ContestMatch {

    public enum ProblemStatus {
        SOLVED("Solved"),
        WORKING("Working"),
        OPEN("Open");

        private final String label;

        ProblemStatus(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final UserAccount participant;
    private final Challenge[] contestProblems;
    private final ProblemStatus[] statuses;
    private int remainingSeconds;
    private int activeIndex;
    private boolean active;

    public ContestMatch(UserAccount participant, Challenge[] contestProblems) {
        this.participant = participant;
        this.contestProblems = contestProblems == null ? new Challenge[0] : contestProblems;
        this.statuses = new ProblemStatus[this.contestProblems.length];
        for (int i = 0; i < this.statuses.length; i++) {
            this.statuses[i] = ProblemStatus.OPEN;
        }
        if (this.statuses.length > 0) {
            this.statuses[0] = ProblemStatus.WORKING;
        }
        this.remainingSeconds = Constants.CONTEST_DURATION_SECONDS;
        this.activeIndex = 0;
        this.active = true;
    }

    public UserAccount getParticipant() {
        return participant;
    }

    public Challenge[] getContestProblems() {
        return contestProblems;
    }

    public int getProblemCount() {
        return contestProblems.length;
    }

    public Challenge getActiveProblem() {
        if (activeIndex < 0 || activeIndex >= contestProblems.length) {
            return null;
        }
        return contestProblems[activeIndex];
    }

    public int getActiveIndex() {
        return activeIndex;
    }

    public void selectProblem(int index) {
        if (index >= 0 && index < contestProblems.length) {
            if (statuses[activeIndex] == ProblemStatus.WORKING) {
                statuses[activeIndex] = ProblemStatus.OPEN;
            }
            activeIndex = index;
            if (statuses[index] != ProblemStatus.SOLVED) {
                statuses[index] = ProblemStatus.WORKING;
            }
        }
    }

    public ProblemStatus getStatusAt(int index) {
        if (index < 0 || index >= statuses.length) {
            return ProblemStatus.OPEN;
        }
        return statuses[index];
    }

    public void markSolved(int index) {
        if (index >= 0 && index < statuses.length) {
            statuses[index] = ProblemStatus.SOLVED;
        }
    }

    public void markSolvedById(int challengeId) {
        for (int i = 0; i < contestProblems.length; i++) {
            if (contestProblems[i].getId() == challengeId) {
                statuses[i] = ProblemStatus.SOLVED;
                break;
            }
        }
    }

    public int getSolvedCount() {
        int count = 0;
        for (ProblemStatus st : statuses) {
            if (st == ProblemStatus.SOLVED) {
                count++;
            }
        }
        return count;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public void setRemainingSeconds(int remainingSeconds) {
        this.remainingSeconds = Math.max(0, remainingSeconds);
    }

    public void decrementSecond() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
        }
    }

    public boolean isTimeUp() {
        return remainingSeconds <= 0;
    }

    public double getRemainingFraction() {
        return (double) remainingSeconds / Constants.CONTEST_DURATION_SECONDS;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void restartTimer() {
        this.remainingSeconds = Constants.CONTEST_DURATION_SECONDS;
        this.active = true;
    }
}
