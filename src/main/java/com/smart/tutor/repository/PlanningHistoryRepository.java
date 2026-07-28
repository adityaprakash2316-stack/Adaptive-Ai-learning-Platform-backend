package com.smart.tutor.repository;

import com.smart.tutor.model.PlanningHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Planning History Repository (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Exposes exactly the query shapes {@code PlanningHistoryService} was written against: two
 * derived finders for {@code GET /api/v1/planning/history/{studentId}}, and three aggregate
 * queries feeding {@code PlanningStatistics} (average confidence, average sequence
 * completeness, and the per-strategy distribution used to build {@code
 * PlanningStatistics#selectedStrategyDistribution()}). Mirrors {@code StrategyHistoryRepository}
 * exactly.
 */
public interface PlanningHistoryRepository extends JpaRepository<PlanningHistory, Long> {

    List<PlanningHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<PlanningHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.confidenceOverall) FROM PlanningHistory h")
    Double averageConfidenceOverall();

    @Query("SELECT AVG(h.sequenceCompleteness) FROM PlanningHistory h")
    Double averageSequenceCompleteness();

    @Query("SELECT h.selectedStrategy, COUNT(h) FROM PlanningHistory h GROUP BY h.selectedStrategy")
    List<Object[]> selectedStrategyDistributionRaw();
}
