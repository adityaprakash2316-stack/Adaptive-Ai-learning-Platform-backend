package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

/**
 * Planning Metrics (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Live, in-process counters -- resets on restart, distinct from the durable {@link
 * PlanningStatistics} {@link PlanningHistoryService} computes from stored rows. Mirrors {@code
 * StrategyMetrics}'s role exactly (see {@code StrategyController#metrics}'s javadoc for why the
 * two stay separate). Thread-safe via {@link LongAdder}/{@link DoubleAdder}/{@link
 * ConcurrentHashMap}, since planning requests can run concurrently across sessions.
 */
@Component
public class PlanningMetrics {

    private final LongAdder totalPlansCreated = new LongAdder();
    private final LongAdder totalPlanningFailures = new LongAdder();
    private final DoubleAdder confidenceSum = new DoubleAdder();
    private final Map<String, LongAdder> plansByStrategy = new ConcurrentHashMap<>();

    public void recordPlanCreated(StrategyType strategy, double confidenceOverall) {
        totalPlansCreated.increment();
        confidenceSum.add(confidenceOverall);
        plansByStrategy.computeIfAbsent(strategy.name(), key -> new LongAdder()).increment();
    }

    public void recordPlanningFailure() {
        totalPlanningFailures.increment();
    }

    public PlanningMetricsSnapshot snapshot() {
        long total = totalPlansCreated.sum();
        double averageConfidence = total == 0 ? 0.0 : confidenceSum.sum() / total;
        Map<String, Long> distribution = plansByStrategy.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().sum()));
        return new PlanningMetricsSnapshot(total, totalPlanningFailures.sum(), averageConfidence, distribution);
    }

    public record PlanningMetricsSnapshot(
            long totalPlansCreated,
            long totalPlanningFailures,
            double averageConfidenceOverall,
            Map<String, Long> plansByStrategy) {
    }
}
