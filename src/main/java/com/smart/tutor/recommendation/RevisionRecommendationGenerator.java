package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class RevisionRecommendationGenerator {

    public Result generate(RecommendationContext context) {
        Objects.requireNonNull(context, "context");

        List<Item> items = new ArrayList<>();

        String scheduleFrequency = deriveScheduleFrequency(context);
        items.add(new Item(Type.REVISION_SCHEDULE, scheduleFrequency,
                "Derived from preferred revision frequency and current engagement level.",
                RecommendationScore.of(scheduleScoreFor(context))));

        String practiceFrequency = derivePracticeFrequency(context);
        items.add(new Item(Type.PRACTICE_FREQUENCY, practiceFrequency,
                "Derived from study frequency and mastery band.",
                RecommendationScore.of(practiceScoreFor(context))));

        double confidenceValue = context.tutorSessions().isEmpty() ? 0.3 : 0.6;
        return new Result(items, RecommendationConfidence.of(confidenceValue));
    }

    private String deriveScheduleFrequency(RecommendationContext context) {
        if (context.analyticsEngagementBand().name().equals("LOW")) {
            return "DAILY";
        }
        return switch (context.personalizationRevisionFrequency().toUpperCase()) {
            case "FREQUENT" -> "DAILY";
            case "OCCASIONAL" -> "WEEKLY";
            case "RARE" -> "BIWEEKLY";
            default -> "WEEKLY";
        };
    }

    private double scheduleScoreFor(RecommendationContext context) {
        return context.analyticsEngagementBand().name().equals("LOW") ? 0.8 : 0.55;
    }

    private String derivePracticeFrequency(RecommendationContext context) {
        if (context.studyFrequency() <= 0.0) {
            return "GET_STARTED";
        }
        if (context.studyFrequency() < 2.0) {
            return "INCREASE_FREQUENCY";
        }
        return "MAINTAIN_FREQUENCY";
    }

    private double practiceScoreFor(RecommendationContext context) {
        return context.studyFrequency() < 2.0 ? 0.7 : 0.45;
    }

    public enum Type { REVISION_SCHEDULE, PRACTICE_FREQUENCY }

    public record Item(Type type, String value, String reason, RecommendationScore score) {
    }

    public record Result(List<Item> items, RecommendationConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
