package com.smart.tutor.difficulty;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class DifficultyFactory {

    public DifficultyProfile build(Long studentId, DifficultyContext context, DifficultyResult result) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(result, "result");

        DifficultyRecommendation recommendation = result.recommendation();
        String difficultyId = "difficulty-" + studentId + "-" + System.currentTimeMillis();

        List<String> supportingFactors = buildSupportingFactors(recommendation);
        DifficultySummary summary = buildSummary(context, recommendation);

        return DifficultyProfile.of(
                difficultyId,
                studentId,
                recommendation.level(),
                recommendation.challengeScore(),
                recommendation.confidence(),
                recommendation.explanation(),
                supportingFactors,
                summary);
    }

    private List<String> buildSupportingFactors(DifficultyRecommendation recommendation) {
        Set<String> factors = new LinkedHashSet<>();
        recommendation.adjustments().forEach(adjustment -> factors.add(
                adjustment.source() + " -> " + adjustment.direction() + ": " + adjustment.reason()));
        return List.copyOf(factors);
    }

    private DifficultySummary buildSummary(DifficultyContext context, DifficultyRecommendation recommendation) {
        String headline = "Difficulty adaptation for student " + context.studentId() + " recommends "
                + recommendation.level() + " with challenge score "
                + String.format("%.2f", recommendation.challengeScore().value())
                + " and confidence " + recommendation.confidence().band() + ".";

        List<String> highlights = new ArrayList<>();
        highlights.add("Recommended difficulty: " + recommendation.level());
        highlights.add("Challenge score band: " + recommendation.challengeScore().band());
        highlights.add("Confidence band: " + recommendation.confidence().band());
        recommendation.adjustments().forEach(adjustment ->
                highlights.add(adjustment.source() + ": " + adjustment.direction()));

        return DifficultySummary.of(headline, highlights);
    }
}
