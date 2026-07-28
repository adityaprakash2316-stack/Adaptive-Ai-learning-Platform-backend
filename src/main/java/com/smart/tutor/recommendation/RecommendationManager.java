package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class RecommendationManager {

    private final RecommendationAnalyzer analyzer;

    public RecommendationManager(RecommendationAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public RecommendationProfile process(RecommendationContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
