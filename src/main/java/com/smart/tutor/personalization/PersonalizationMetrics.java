package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class PersonalizationMetrics {

    private final LongAdder totalProfilesGenerated = new LongAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();
    private final LongAdder totalPreferencesGenerated = new LongAdder();
    private final LongAdder totalInsightsGenerated = new LongAdder();

    public void recordProfileGenerated(PersonalizationResult result) {
        totalProfilesGenerated.increment();
        confidenceSum.add(averageConfidence(result));
        totalPreferencesGenerated.add(result.preferences().size());
        totalInsightsGenerated.add(result.insights().size());
    }

    private double averageConfidence(PersonalizationResult result) {
        return List.of(
                        result.learningStyle().confidence().value(),
                        result.studyPattern().confidence().value(),
                        result.pace().confidence().value(),
                        result.revision().confidence().value(),
                        result.interaction().confidence().value())
                .stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    public Snapshot snapshot() {
        long total = totalProfilesGenerated.sum();
        return new Snapshot(
                total,
                total == 0 ? 0.0 : confidenceSum.sum() / total,
                totalPreferencesGenerated.sum(),
                totalInsightsGenerated.sum());
    }

    public record Snapshot(long totalProfilesGenerated, double averageConfidence, long totalPreferencesGenerated,
                            long totalInsightsGenerated) {
    }
}
