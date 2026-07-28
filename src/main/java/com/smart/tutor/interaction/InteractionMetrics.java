package com.smart.tutor.interaction;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Interaction Metrics (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Live, in-process counters -- reset on restart, distinct from the durable {@link
 * InteractionStatistics} {@link InteractionHistoryService} computes from stored rows. Mirrors
 * {@code LessonMetrics}'s role exactly from Chapter 10C. Thread-safe via {@link LongAdder}/{@link
 * DoubleAdder}, since interaction evaluation across many students runs concurrently. Backs {@code
 * GET /api/v1/interaction/metrics}.
 */
@Component
public class InteractionMetrics {

    private final LongAdder totalInteractionsStarted = new LongAdder();
    private final LongAdder totalInteractionsEvaluated = new LongAdder();
    private final LongAdder totalCorrect = new LongAdder();
    private final LongAdder totalIncorrect = new LongAdder();
    private final LongAdder totalPartial = new LongAdder();
    private final LongAdder totalSkipped = new LongAdder();
    private final DoubleAdder interactionScoreSum = new DoubleAdder();
    private final LongAdder totalInteractionTracksCompleted = new LongAdder();

    public void recordInteractionStarted() {
        totalInteractionsStarted.increment();
    }

    public void recordInteractionEvaluated(InteractionEvaluation.CorrectnessLevel correctness, double score) {
        totalInteractionsEvaluated.increment();
        interactionScoreSum.add(score);
        switch (correctness) {
            case CORRECT -> totalCorrect.increment();
            case INCORRECT -> totalIncorrect.increment();
            case PARTIAL -> totalPartial.increment();
            case SKIPPED -> totalSkipped.increment();
        }
    }

    public void recordInteractionTrackCompleted() {
        totalInteractionTracksCompleted.increment();
    }

    public InteractionMetricsSnapshot snapshot() {
        long evaluated = totalInteractionsEvaluated.sum();
        double averageScore = evaluated == 0 ? 0.0 : interactionScoreSum.sum() / evaluated;
        double correctRate = evaluated == 0 ? 0.0 : (double) totalCorrect.sum() / evaluated;
        return new InteractionMetricsSnapshot(
                totalInteractionsStarted.sum(),
                evaluated,
                totalCorrect.sum(),
                totalIncorrect.sum(),
                totalPartial.sum(),
                totalSkipped.sum(),
                totalInteractionTracksCompleted.sum(),
                averageScore,
                correctRate);
    }

    public record InteractionMetricsSnapshot(
            long totalInteractionsStarted,
            long totalInteractionsEvaluated,
            long totalCorrect,
            long totalIncorrect,
            long totalPartial,
            long totalSkipped,
            long totalInteractionTracksCompleted,
            double averageInteractionScore,
            double correctRate) {
    }
}
