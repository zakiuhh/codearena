package com.codearena.model;

/**
 * Hint reveal counter for one challenge (Chapters 9, 10).
 * Replaces a Map entry with a small object stored in an ArrayList and found by linear search.
 */
public class HintCounter {

    private final int challengeId;
    private int count;

    public HintCounter(int challengeId) {
        this.challengeId = challengeId;
        this.count = 0;
    }

    public int getChallengeId() {
        return challengeId;
    }

    public int getCount() {
        return count;
    }

    public void increment() {
        count++;
    }

    public void setCount(int count) {
        this.count = Math.max(0, count);
    }
}
