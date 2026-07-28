package com.smart.tutor.analytics;

import com.smart.tutor.repository.AnalyticsHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Analytics Statistics Service (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>Note this is split out from {@link AnalyticsHistoryService} as its own {@code @Service},
 * unlike {@code AdaptationHistoryService}, which computes {@code AdaptationStatistics} inline.
 * The brief names {@code AnalyticsStatisticsService} explicitly as a separate class, so honoring
 * that literally rather than folding it back into the history service.
 */
@Service
public class AnalyticsStatisticsService {

    private final AnalyticsHistoryRepository repository;

    public AnalyticsStatisticsService(AnalyticsHistoryRepository repository) {
        this.repository = repository;
    }

    public AnalyticsStatistics compute() {
        long total = repository.count();
        if (total == 0) {
            return AnalyticsStatistics.empty();
        }
        double averageMastery = orZero(repository.averageMasteryScore());
        double averageEngagement = orZero(repository.averageEngagementScore());
        double averageAccuracy = orZero(repository.averageAccuracyScore());
        double averageVelocity = orZero(repository.averageLearningVelocity());

        List<Object[]> rawDistribution = repository.masteryBandDistributionRaw();
        Map<String, Long> masteryBandDistribution = rawDistribution.stream()
                .collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));

        return new AnalyticsStatistics(total, averageMastery, averageEngagement, averageAccuracy, averageVelocity,
                masteryBandDistribution);
    }

    private double orZero(Double value) {
        return value == null ? 0.0 : value;
    }
}
