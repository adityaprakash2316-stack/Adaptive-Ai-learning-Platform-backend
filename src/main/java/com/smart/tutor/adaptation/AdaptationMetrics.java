package com.smart.tutor.adaptation;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class AdaptationMetrics {

    private final LongAdder totalAdaptationsApplied = new LongAdder();
    private final LongAdder totalStruggling = new LongAdder();
    private final LongAdder totalDeveloping = new LongAdder();
    private final LongAdder totalProgressing = new LongAdder();
    private final LongAdder totalProficient = new LongAdder();
    private final LongAdder totalExcelling = new LongAdder();
    private final DoubleAdder sessionPerformanceSum = new DoubleAdder();
    private final LongAdder totalConceptsReinforced = new LongAdder();
    private final LongAdder totalConceptsFlagged = new LongAdder();

    public void recordAdaptationApplied(AdaptationState state, double overallSessionPerformance,
                                         int conceptsReinforced, int conceptsFlagged) {
        totalAdaptationsApplied.increment();
        sessionPerformanceSum.add(overallSessionPerformance);
        totalConceptsReinforced.add(conceptsReinforced);
        totalConceptsFlagged.add(conceptsFlagged);
        switch (state) {
            case STRUGGLING -> totalStruggling.increment();
            case DEVELOPING -> totalDeveloping.increment();
            case PROGRESSING -> totalProgressing.increment();
            case PROFICIENT -> totalProficient.increment();
            case EXCELLING -> totalExcelling.increment();
        }
    }

    public AdaptationMetricsSnapshot snapshot() {
        long applied = totalAdaptationsApplied.sum();
        double averagePerformance = applied == 0 ? 0.0 : sessionPerformanceSum.sum() / applied;
        return new AdaptationMetricsSnapshot(
                applied,
                totalStruggling.sum(),
                totalDeveloping.sum(),
                totalProgressing.sum(),
                totalProficient.sum(),
                totalExcelling.sum(),
                totalConceptsReinforced.sum(),
                totalConceptsFlagged.sum(),
                averagePerformance);
    }

    public record AdaptationMetricsSnapshot(
            long totalAdaptationsApplied,
            long totalStruggling,
            long totalDeveloping,
            long totalProgressing,
            long totalProficient,
            long totalExcelling,
            long totalConceptsReinforced,
            long totalConceptsFlagged,
            double averageSessionPerformance) {
    }
}
