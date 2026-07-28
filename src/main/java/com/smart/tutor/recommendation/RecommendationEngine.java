package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class RecommendationEngine {

    private final RecommendationManager manager;

    public RecommendationEngine(RecommendationManager manager) {
        this.manager = manager;
    }

    public Outcome generate(RecommendationContext context) {
        Objects.requireNonNull(context, "context");
        RecommendationProfile profile = manager.process(context);
        return new Outcome(profile);
    }

    public record Outcome(RecommendationProfile profile) {
        public Outcome {
            Objects.requireNonNull(profile, "profile");
        }
    }
}
