package com.smart.tutor.insights;

import com.smart.tutor.model.AnalyticsHistory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Time-based Performance Analysis (Learning Insights Engine).
 *
 * <p>Buckets a student's already-persisted {@code AnalyticsHistory} snapshots (one row per {@code
 * LearningAnalyticsService#generate} call) into rolling 7/30/90-day windows. This reuses history
 * that {@code AnalyticsHistoryService} already owns and writes -- the Insights Engine never writes
 * to {@code analytics_history} itself, it only reads and re-buckets by time.
 */
@Component
public class TimeBasedPerformanceAnalyzer {

    private static final int[] WINDOW_DAYS = {7, 30, 90};
    private static final String[] WINDOW_LABELS = {"Last 7 days", "Last 30 days", "Last 90 days"};

    public List<TimeWindowPerformance> analyze(InsightsContext context) {
        Objects.requireNonNull(context, "context");
        List<AnalyticsHistory> snapshots = context.historicalSnapshots();
        LocalDateTime now = LocalDateTime.now();

        return java.util.stream.IntStream.range(0, WINDOW_DAYS.length)
                .mapToObj(i -> windowFor(snapshots, now, WINDOW_LABELS[i], WINDOW_DAYS[i]))
                .toList();
    }

    private static TimeWindowPerformance windowFor(List<AnalyticsHistory> snapshots, LocalDateTime now,
                                                     String label, int days) {
        LocalDateTime cutoff = now.minusDays(days);
        List<AnalyticsHistory> inWindow = snapshots.stream()
                .filter(h -> timestampOf(h) != null && !timestampOf(h).isBefore(cutoff))
                .toList();

        if (inWindow.isEmpty()) {
            return new TimeWindowPerformance(label, days, 0, 0.0, 0.0, 0.0);
        }
        double avgMastery = inWindow.stream().mapToDouble(AnalyticsHistory::getMasteryScore).average().orElse(0.0);
        double avgEngagement = inWindow.stream().mapToDouble(AnalyticsHistory::getEngagementScore).average().orElse(0.0);
        double avgAccuracy = inWindow.stream().mapToDouble(AnalyticsHistory::getAccuracyScore).average().orElse(0.0);
        return new TimeWindowPerformance(label, days, inWindow.size(), avgMastery, avgEngagement, avgAccuracy);
    }

    private static LocalDateTime timestampOf(AnalyticsHistory h) {
        return h.getGeneratedAt() != null ? h.getGeneratedAt() : h.getCreatedAt();
    }
}
