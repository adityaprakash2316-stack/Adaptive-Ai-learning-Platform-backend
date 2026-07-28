package com.smart.tutor.repository;
import com.smart.tutor.model.StrategyHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
/**
 * Strategy History Repository (Chapter 9D -- Strategy Selection Engine).
 *
 * Mirrors {@code LearningDiagnosisHistoryRepository}'s shape exactly:
 * per-student/session lookups, a recent-rows window for dashboards, and
 * a set of database-side aggregate queries backing {@code
 * StrategyStatistics} so the growing-without-bound history table is
 * never pulled fully into memory just to average a column.
 */
public interface StrategyHistoryRepository extends JpaRepository<StrategyHistory, Long> {
    List<StrategyHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<StrategyHistory> findBySessionIdOrderByCreatedAtDesc(Long sessionId);
    List<StrategyHistory> findTop50ByOrderByCreatedAtDesc();
    long countBySelectedStrategy(String selectedStrategy);
    /** Backs StrategyStatistics -- computed in the database rather than pulled into memory and
     * averaged in Java, since this table is expected to grow without bound (one row per
     * StrategySelectionEngine#select call ever made). */
    @Query("SELECT AVG(h.confidenceOverall) FROM StrategyHistory h")
    Double averageConfidenceOverall();
    @Query("SELECT AVG(h.rankingScore) FROM StrategyHistory h")
    Double averageRankingScore();
    @Query("SELECT AVG(h.rankingMargin) FROM StrategyHistory h")
    Double averageRankingMargin();
    /** One [strategy, count] pair per distinct selectedStrategy value observed so far. */
    @Query("SELECT h.selectedStrategy, COUNT(h) FROM StrategyHistory h GROUP BY h.selectedStrategy")
    List<Object[]> selectedStrategyDistributionRaw();
}
