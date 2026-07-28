package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class DifficultyAdaptationManager {

    private final DifficultyAdaptationAnalyzer analyzer;

    public DifficultyAdaptationManager(DifficultyAdaptationAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public DifficultyRecommendation process(DifficultyContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
