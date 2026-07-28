package com.smart.tutor.adaptive;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Tutor Metrics (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Live, in-process counters -- reset on restart, distinct from the durable {@link
 * TutorStatistics} {@code TutorHistoryService} computes from stored rows. Mirrors {@code
 * ExecutionMetrics}'s role exactly. Thread-safe via {@link LongAdder}/{@link DoubleAdder}, since
 * tutoring sessions across many students run concurrently.
 */
@Component
public class TutorMetrics {

    private final LongAdder totalSessionsStarted = new LongAdder();
    private final LongAdder totalSessionsCompleted = new LongAdder();
    private final LongAdder totalSessionsCancelled = new LongAdder();
    private final LongAdder totalSessionsPaused = new LongAdder();
    private final DoubleAdder completionPercentageSum = new DoubleAdder();
    private final LongAdder totalSessionsEnded = new LongAdder();

    public void recordSessionStarted() {
        totalSessionsStarted.increment();
    }

    public void recordSessionPaused() {
        totalSessionsPaused.increment();
    }

    public void recordSessionEnded(boolean completed, double completionPercentage) {
        totalSessionsEnded.increment();
        completionPercentageSum.add(completionPercentage);
        if (completed) {
            totalSessionsCompleted.increment();
        } else {
            totalSessionsCancelled.increment();
        }
    }

    public TutorMetricsSnapshot snapshot() {
        long ended = totalSessionsEnded.sum();
        double averageCompletion = ended == 0 ? 0.0 : completionPercentageSum.sum() / ended;
        return new TutorMetricsSnapshot(
                totalSessionsStarted.sum(),
                totalSessionsCompleted.sum(),
                totalSessionsCancelled.sum(),
                totalSessionsPaused.sum(),
                averageCompletion);
    }

    public record TutorMetricsSnapshot(
            long totalSessionsStarted,
            long totalSessionsCompleted,
            long totalSessionsCancelled,
            long totalSessionsPaused,
            double averageCompletionPercentage) {
    }
}
