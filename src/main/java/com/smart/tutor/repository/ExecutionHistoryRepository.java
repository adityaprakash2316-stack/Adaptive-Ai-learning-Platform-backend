package com.smart.tutor.repository;

import com.smart.tutor.model.ExecutionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Execution History Repository (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Exposes exactly the query shapes {@code ExecutionHistoryService} is written against: two
 * derived finders for {@code GET /api/v1/execution/history/{studentId}}, two aggregate queries
 * feeding {@code ExecutionStatistics} (average confidence, average stage coverage), and two
 * count queries used to build {@code ExecutionStatistics#validationDistribution()}. Mirrors
 * {@code PlanningHistoryRepository} exactly, aside from grouping by validity instead of by
 * strategy (this package has no dependency on {@code StrategyType}).
 */
public interface ExecutionHistoryRepository extends JpaRepository<ExecutionHistory, Long> {

    List<ExecutionHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ExecutionHistory> findTop50ByOrderByCreatedAtDesc();

    long countByValid(boolean valid);

    @Query("SELECT AVG(h.confidenceOverall) FROM ExecutionHistory h")
    Double averageConfidenceOverall();

    @Query("SELECT AVG(h.stageCoverage) FROM ExecutionHistory h")
    Double averageStageCoverage();
}
