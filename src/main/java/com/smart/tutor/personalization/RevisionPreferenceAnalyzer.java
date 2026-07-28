package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class RevisionPreferenceAnalyzer {

    public Result analyze(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");

        List<LocalDateTime> sessionStarts = context.tutorSessions().stream()
                .map(PersonalizationContext.TutorSessionSnapshot::startedAt)
                .filter(Objects::nonNull)
                .sorted(Comparator.naturalOrder())
                .toList();

        double averageGapHours = averageGapHours(sessionStarts);
        RevisionFrequency frequency = frequency(averageGapHours, context.weakConcepts().size());

        double confidenceValue = sessionStarts.size() < 2 ? 0.2 : Math.min(1.0, 0.3 + (sessionStarts.size() / 15.0));

        return new Result(frequency, PersonalizationConfidence.of(confidenceValue), averageGapHours);
    }

    private double averageGapHours(List<LocalDateTime> sessionStarts) {
        if (sessionStarts.size() < 2) {
            return 0.0;
        }
        long totalHours = 0;
        for (int i = 1; i < sessionStarts.size(); i++) {
            totalHours += Duration.between(sessionStarts.get(i - 1), sessionStarts.get(i)).toHours();
        }
        return (double) totalHours / (sessionStarts.size() - 1);
    }

    private RevisionFrequency frequency(double averageGapHours, int weakConceptCount) {
        if (averageGapHours <= 0.0) {
            return weakConceptCount > 0 ? RevisionFrequency.WEEKLY : RevisionFrequency.PERIODIC;
        }
        if (averageGapHours <= 30.0) {
            return RevisionFrequency.IMMEDIATE;
        }
        if (averageGapHours <= 168.0) {
            return RevisionFrequency.WEEKLY;
        }
        return RevisionFrequency.PERIODIC;
    }

    public enum RevisionFrequency { IMMEDIATE, WEEKLY, PERIODIC }

    public record Result(RevisionFrequency frequency, PersonalizationConfidence confidence, double averageGapHours) {
    }
}
