package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.AnalyticsHistoryService;
import com.smart.tutor.model.AnalyticsHistory;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class HistoricalAnalyticsService {

    private static final int WEEKS_BACK = 12;

    private final AnalyticsHistoryService analyticsHistoryService;

    public HistoricalAnalyticsService(AnalyticsHistoryService analyticsHistoryService) {
        this.analyticsHistoryService = analyticsHistoryService;
    }

    public List<HistoricalTrendPoint> analyze(List<Long> studentIds) {
        Objects.requireNonNull(studentIds, "studentIds");

        List<AnalyticsHistory> allSnapshots = studentIds.stream()
                .distinct()
                .flatMap(id -> analyticsHistoryService.forStudent(id).stream())
                .toList();

        LocalDate cutoff = LocalDate.now().minusWeeks(WEEKS_BACK);

        Map<LocalDate, List<AnalyticsHistory>> byWeek = allSnapshots.stream()
                .filter(h -> timestampOf(h) != null)
                .filter(h -> !timestampOf(h).toLocalDate().isBefore(cutoff))
                .collect(Collectors.groupingBy(h -> weekStartOf(timestampOf(h)), TreeMap::new, Collectors.toList()));

        return byWeek.entrySet().stream()
                .map(e -> toPoint(e.getKey(), e.getValue()))
                .toList();
    }

    private static HistoricalTrendPoint toPoint(LocalDate weekStart, List<AnalyticsHistory> snapshots) {
        double avgMastery = snapshots.stream().mapToDouble(AnalyticsHistory::getMasteryScore).average().orElse(0.0);
        double avgEngagement = snapshots.stream().mapToDouble(AnalyticsHistory::getEngagementScore).average().orElse(0.0);
        double avgAccuracy = snapshots.stream().mapToDouble(AnalyticsHistory::getAccuracyScore).average().orElse(0.0);
        return new HistoricalTrendPoint(weekStart, snapshots.size(), avgMastery, avgEngagement, avgAccuracy);
    }

    private static LocalDate weekStartOf(java.time.LocalDateTime timestamp) {
        return timestamp.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static java.time.LocalDateTime timestampOf(AnalyticsHistory h) {
        return h.getGeneratedAt() != null ? h.getGeneratedAt() : h.getCreatedAt();
    }
}
