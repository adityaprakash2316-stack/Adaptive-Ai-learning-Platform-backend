package com.smart.tutor.repository;

import com.smart.tutor.model.AnalyticsHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Analytics History Repository (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>Mirrors {@code LearningDiagnosisHistoryRepository}'s pattern: per-student lookups, a
 * recent-rows window, and database-side aggregate queries backing {@code AnalyticsStatistics} so
 * this unbounded-growth table (one row per {@code LearningAnalyticsService#generate} call ever
 * made) is never pulled fully into memory just to average a column.
 */
public interface AnalyticsHistoryRepository extends JpaRepository<AnalyticsHistory, Long> {

    List<AnalyticsHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<AnalyticsHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.masteryScore) FROM AnalyticsHistory h")
    Double averageMasteryScore();

    @Query("SELECT AVG(h.engagementScore) FROM AnalyticsHistory h")
    Double averageEngagementScore();

    @Query("SELECT AVG(h.accuracyScore) FROM AnalyticsHistory h")
    Double averageAccuracyScore();

    @Query("SELECT AVG(h.learningVelocityValue) FROM AnalyticsHistory h")
    Double averageLearningVelocity();

    /** One [band, count] pair per distinct masteryBand value observed so far. */
    @Query("SELECT h.masteryBand, COUNT(h) FROM AnalyticsHistory h GROUP BY h.masteryBand")
    List<Object[]> masteryBandDistributionRaw();
}
