package com.smart.tutor.insights;

import java.util.Objects;

public record ActionableInsight(Category category, String title, String description, Priority priority,
                                 boolean aiGenerated) {

    public ActionableInsight {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(priority, "priority");
    }

    public enum Category { WEAK_TOPIC, STRONG_TOPIC, GOAL, TREND, STUDY_PLAN, PREDICTION }

    public enum Priority { LOW, MEDIUM, HIGH }
}
