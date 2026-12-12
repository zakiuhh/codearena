package com.codearena.model;

/**
 * Contract for domain tasks that compute awarded points (Chapter 13: Interfaces).
 */
public interface Scorable {

    int getMaxPoints();

    int calculateScore(int hintsUsed);
}
