package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ResourceRecommendationGenerator {

    public Result generate(RecommendationContext context) {
        Objects.requireNonNull(context, "context");

        List<Item> items = new ArrayList<>();
        String style = context.personalizationLearningStyle().toUpperCase();

        switch (style) {
            case "VISUAL" -> items.add(new Item(Type.VIDEO, "Concept walkthrough video",
                    "Preferred learning style is visual.", RecommendationScore.of(0.75)));
            case "TEXTUAL" -> items.add(new Item(Type.NOTES, "Concept notes",
                    "Preferred learning style is textual.", RecommendationScore.of(0.75)));
            case "PROJECT_BASED" -> items.add(new Item(Type.EXAMPLES, "Applied project examples",
                    "Preferred learning style is project-based.", RecommendationScore.of(0.7)));
            case "EXAMPLE_DRIVEN" -> items.add(new Item(Type.EXAMPLES, "Worked examples",
                    "Preferred learning style is example-driven.", RecommendationScore.of(0.7)));
            default -> items.add(new Item(Type.REFERENCE_MATERIAL, "Reference material",
                    "Default resource for interactive learners.", RecommendationScore.of(0.55)));
        }

        if (context.analyticsAccuracyBand().name().equals("LOW")) {
            items.add(new Item(Type.ARTICLE, "Foundational concept article",
                    "Accuracy band is low, supplementary reading is recommended.", RecommendationScore.of(0.6)));
        }

        double confidenceValue = context.personalizationConfidenceValue();
        return new Result(items, RecommendationConfidence.of(confidenceValue));
    }

    public enum Type { NOTES, EXAMPLES, REFERENCE_MATERIAL, VIDEO, ARTICLE }

    public record Item(Type type, String title, String reason, RecommendationScore score) {
    }

    public record Result(List<Item> items, RecommendationConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
