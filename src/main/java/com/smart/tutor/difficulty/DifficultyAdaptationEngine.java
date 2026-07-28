package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class DifficultyAdaptationEngine {

    private final DifficultyAdaptationManager manager;

    public DifficultyAdaptationEngine(DifficultyAdaptationManager manager) {
        this.manager = manager;
    }

    public DifficultyResult adapt(DifficultyContext context) {
        Objects.requireNonNull(context, "context");
        DifficultyRecommendation recommendation = manager.process(context);
        return new DifficultyResult(recommendation);
    }
}
