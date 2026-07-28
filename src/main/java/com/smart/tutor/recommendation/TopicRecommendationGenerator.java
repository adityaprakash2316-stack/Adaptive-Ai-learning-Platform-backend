package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class TopicRecommendationGenerator {

    public Result generate(RecommendationContext context) {
        Objects.requireNonNull(context, "context");

        List<Item> items = new ArrayList<>();

        for (String weakConcept : context.weakConcepts()) {
            items.add(new Item(Type.REVISION_TOPIC, weakConcept,
                    "Revisit " + weakConcept + " to close a detected weak area.",
                    RecommendationScore.of(0.8)));
        }

        if (context.analyticsMasteryBand().name().equals("HIGH")
                && context.analyticsAccuracyBand().name().equals("HIGH")) {
            for (String strongConcept : context.strongConcepts()) {
                items.add(new Item(Type.ADVANCED_TOPIC, strongConcept,
                        "Explore an advanced extension of " + strongConcept + " given strong mastery.",
                        RecommendationScore.of(0.65)));
            }
        }

        if (items.isEmpty()) {
            items.add(new Item(Type.NEXT_CONCEPT, "Next curriculum concept",
                    "Continue with the next concept in the curriculum sequence.",
                    RecommendationScore.of(0.5)));
        }

        double confidenceValue = context.weakConcepts().isEmpty() && context.strongConcepts().isEmpty() ? 0.3 : 0.7;
        return new Result(items, RecommendationConfidence.of(confidenceValue));
    }

    public enum Type { NEXT_CONCEPT, REVISION_TOPIC, ADVANCED_TOPIC }

    public record Item(Type type, String topic, String reason, RecommendationScore score) {
    }

    public record Result(List<Item> items, RecommendationConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
