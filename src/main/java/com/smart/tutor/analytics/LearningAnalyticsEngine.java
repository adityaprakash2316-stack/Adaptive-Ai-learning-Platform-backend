package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class LearningAnalyticsEngine {

    private final LearningAnalyticsManager manager;

    public LearningAnalyticsEngine(LearningAnalyticsManager manager) {
        this.manager = manager;
    }

    public Outcome generate(LearningAnalyticsContext context) {
        Objects.requireNonNull(context, "context");
        LearningAnalyticsResult result = manager.process(context);
        return new Outcome(result);
    }

    public record Outcome(LearningAnalyticsResult result) {
        public Outcome {
            Objects.requireNonNull(result, "result");
        }
    }
}
