package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class PracticeRecommendationGenerator {

    public Result generate(RecommendationContext context) {
        Objects.requireNonNull(context, "context");

        List<Item> items = new ArrayList<>();

        if (context.analyticsAccuracyBand().name().equals("LOW")) {
            items.add(new Item(Type.PRACTICE_EXERCISE, "Foundational practice exercises",
                    "Accuracy is low, so guided practice exercises are recommended.",
                    RecommendationScore.of(0.85)));
        }

        if (context.averageHintUsage() > 2.0) {
            items.add(new Item(Type.REVISION_EXERCISE, "Hint-reduction revision exercises",
                    "High average hint usage suggests revision exercises focused on independence.",
                    RecommendationScore.of(0.7)));
        }

        if (context.analyticsMasteryBand().name().equals("HIGH") || context.analyticsAccuracyBand().name().equals("HIGH")) {
            items.add(new Item(Type.CODING_CHALLENGE, "Coding challenge",
                    "Strong mastery and accuracy support a more difficult coding challenge.",
                    RecommendationScore.of(0.75)));
        }

        if (context.personalizationLearningStyle().equalsIgnoreCase("PROJECT_BASED")) {
            items.add(new Item(Type.MINI_PROJECT, "Mini project",
                    "Preferred learning style is project-based, so a mini project is recommended.",
                    RecommendationScore.of(0.6)));
        }

        if (items.isEmpty()) {
            items.add(new Item(Type.PRACTICE_EXERCISE, "Standard practice exercises",
                    "Baseline practice exercises to maintain steady progress.",
                    RecommendationScore.of(0.5)));
        }

        double confidenceValue = context.interactions().isEmpty() ? 0.3 : 0.65;
        return new Result(items, RecommendationConfidence.of(confidenceValue));
    }

    public enum Type { CODING_CHALLENGE, PRACTICE_EXERCISE, REVISION_EXERCISE, MINI_PROJECT }

    public record Item(Type type, String title, String reason, RecommendationScore score) {
    }

    public record Result(List<Item> items, RecommendationConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
