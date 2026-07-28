package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class LearningAnalyticsManager {

    private final LearningAnalyticsAnalyzer analyzer;

    public LearningAnalyticsManager(LearningAnalyticsAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public LearningAnalyticsResult process(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
