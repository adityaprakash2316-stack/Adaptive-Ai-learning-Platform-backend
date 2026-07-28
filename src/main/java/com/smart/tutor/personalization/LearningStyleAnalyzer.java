package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class LearningStyleAnalyzer {

    public Result analyze(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");

        Map<String, Long> lessonTypeCounts = new HashMap<>();
        for (PersonalizationContext.InteractionSnapshot interaction : context.interactions()) {
            String lessonType = interaction.lessonType() == null ? "UNKNOWN" : interaction.lessonType();
            lessonTypeCounts.merge(lessonType, 1L, Long::sum);
        }

        Style style = deriveStyle(context, lessonTypeCounts);
        double confidenceValue = context.interactions().isEmpty() ? 0.2
                : Math.min(1.0, 0.3 + (lessonTypeCounts.isEmpty() ? 0.0
                        : (double) dominantCount(lessonTypeCounts) / context.interactions().size()));

        return new Result(style, PersonalizationConfidence.of(confidenceValue), Map.copyOf(lessonTypeCounts));
    }

    private Style deriveStyle(PersonalizationContext context, Map<String, Long> lessonTypeCounts) {
        String dominantLessonType = dominantKey(lessonTypeCounts);
        String favoriteExampleType = context.favoriteExampleType();
        String profileLearningStyle = context.profileLearningStyle();

        if (favoriteExampleType != null && favoriteExampleType.equalsIgnoreCase("PROJECT")) {
            return Style.PROJECT_BASED;
        }
        if (favoriteExampleType != null && favoriteExampleType.equalsIgnoreCase("REAL_WORLD")) {
            return Style.EXAMPLE_DRIVEN;
        }
        if (dominantLessonType != null) {
            return switch (dominantLessonType) {
                case "QUIZ", "PRACTICE" -> Style.INTERACTIVE;
                case "VISUAL", "DIAGRAM" -> Style.VISUAL;
                case "READING", "EXPLANATION" -> Style.TEXTUAL;
                default -> Style.EXAMPLE_DRIVEN;
            };
        }
        if (profileLearningStyle != null && profileLearningStyle.equalsIgnoreCase("DEEP_LEARNER")) {
            return Style.TEXTUAL;
        }
        return Style.INTERACTIVE;
    }

    private String dominantKey(Map<String, Long> counts) {
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private long dominantCount(Map<String, Long> counts) {
        return counts.values().stream().mapToLong(Long::longValue).max().orElse(0L);
    }

    public enum Style { VISUAL, TEXTUAL, INTERACTIVE, PROJECT_BASED, EXAMPLE_DRIVEN }

    public record Result(Style style, PersonalizationConfidence confidence, Map<String, Long> lessonTypeDistribution) {
    }
}
