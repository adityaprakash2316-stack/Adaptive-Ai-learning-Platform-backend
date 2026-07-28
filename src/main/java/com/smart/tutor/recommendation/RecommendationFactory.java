package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class RecommendationFactory {

    public RecommendationResult build(Long studentId, RecommendationContext context,
                                       RecommendationEngine.Outcome outcome) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        RecommendationProfile profile = outcome.profile();
        String recommendationId = "recommendation-" + studentId + "-" + System.currentTimeMillis();

        RecommendationResult.Priority priority = derivePriority(profile.overallScore());
        RecommendationSummary summary = buildSummary(context, profile, priority);

        return RecommendationResult.of(
                recommendationId,
                studentId,
                profile.topics().items(),
                profile.practice().items(),
                profile.revision().items(),
                profile.resources().items(),
                priority,
                profile.overallScore(),
                profile.overallConfidence(),
                profile.reasons(),
                summary);
    }

    private RecommendationResult.Priority derivePriority(RecommendationScore overallScore) {
        return switch (overallScore.band()) {
            case HIGH -> RecommendationResult.Priority.HIGH;
            case MEDIUM -> RecommendationResult.Priority.MEDIUM;
            case LOW -> RecommendationResult.Priority.LOW;
        };
    }

    private RecommendationSummary buildSummary(RecommendationContext context, RecommendationProfile profile,
                                                RecommendationResult.Priority priority) {
        String headline = "Recommendation set for student " + context.studentId() + " covering "
                + profile.topics().items().size() + " topic(s), " + profile.practice().items().size()
                + " practice item(s), " + profile.revision().items().size() + " revision item(s), and "
                + profile.resources().items().size() + " resource(s).";

        List<String> highlights = new ArrayList<>();
        highlights.add("Priority: " + priority);
        highlights.add("Overall score: " + profile.overallScore().band());
        highlights.add("Overall confidence: " + profile.overallConfidence().band());
        if (!profile.topics().items().isEmpty()) {
            highlights.add("Top topic: " + profile.topics().items().get(0).topic());
        }
        if (!profile.practice().items().isEmpty()) {
            highlights.add("Top practice: " + profile.practice().items().get(0).title());
        }

        return RecommendationSummary.of(headline, highlights);
    }
}
