package com.smart.tutor.lesson;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

/**
 * Lesson Metrics (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Live, in-process counters -- reset on restart, distinct from the durable {@link
 * LessonStatistics} {@link LessonHistoryService} computes from stored rows. Mirrors {@code
 * ConversationMetrics}'s role exactly from Chapter 10B. Thread-safe via {@link LongAdder}/{@link
 * DoubleAdder}, since lesson delivery across many students runs concurrently. Backs {@code GET
 * /api/v1/lesson/metrics}.
 */
@Component
public class LessonMetrics {

    private final LongAdder totalLessonsStarted = new LongAdder();
    private final LongAdder totalLessonsDelivered = new LongAdder();
    private final LongAdder totalLessonTracksCompleted = new LongAdder();
    private final DoubleAdder completedDeliveryCountSum = new DoubleAdder();

    public void recordLessonStarted() {
        totalLessonsStarted.increment();
    }

    public void recordLessonDelivered() {
        totalLessonsDelivered.increment();
    }

    public void recordLessonTrackCompleted(int deliveryCount) {
        totalLessonTracksCompleted.increment();
        completedDeliveryCountSum.add(deliveryCount);
    }

    public LessonMetricsSnapshot snapshot() {
        long completed = totalLessonTracksCompleted.sum();
        double averageDeliveries = completed == 0 ? 0.0 : completedDeliveryCountSum.sum() / completed;
        return new LessonMetricsSnapshot(
                totalLessonsStarted.sum(),
                totalLessonsDelivered.sum(),
                completed,
                averageDeliveries);
    }

    public record LessonMetricsSnapshot(
            long totalLessonsStarted,
            long totalLessonsDelivered,
            long totalLessonTracksCompleted,
            double averageDeliveriesPerCompletedTrack) {
    }
}
