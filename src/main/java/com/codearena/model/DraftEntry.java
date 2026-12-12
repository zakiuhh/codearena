package com.codearena.model;

/**
 * Editor draft for one challenge/language pair (Chapters 9, 10, 11).
 * Replaces a Map entry with a small object stored in an ArrayList and found by linear search.
 */
public class DraftEntry {

    private final int challengeId;
    private final String language;
    private String code;

    public DraftEntry(int challengeId, String language, String code) {
        this.challengeId = challengeId;
        this.language = language == null ? "" : language;
        this.code = code == null ? "" : code;
    }

    public int getChallengeId() {
        return challengeId;
    }

    public String getLanguage() {
        return language;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code == null ? "" : code;
    }

    public boolean matches(int challengeId, String language) {
        String other = language == null ? "" : language;
        return this.challengeId == challengeId && this.language.equalsIgnoreCase(other);
    }
}
