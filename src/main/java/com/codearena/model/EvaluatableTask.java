package com.codearena.model;

/**
 * Abstract base task supporting polymorphic evaluation (Chapter 13: Abstract Classes).
 */
public abstract class EvaluatableTask {

    protected int id;
    protected String title;

    protected EvaluatableTask(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Evaluates a user solution or code snippet against this task's verification rules.
     */
    public abstract EvaluationResult evaluate(String language, String code, boolean sampleOnly, int hintsUsed);
}
