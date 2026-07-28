package com.smart.tutor.repository;

import com.smart.tutor.model.LearningDiagnosisHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Learning Diagnosis History Repository (Chapter 9C -- Learning
 * Diagnosis Engine).
 *
 * Mirrors {@code ReasoningHistoryRepository}'s shape exactly: per-
 * student/session lookups, a recent-rows window for dashboards, and a
 * set of database-side aggregate queries backing {@code
 * LearningDiagnosisStatistics} so the growing-without-bound history
 * table is never pulled fully into memory just to average a column.
 */
public interface LearningDiagnosisHistoryRepository extends JpaRepository<LearningDiagnosisHistory, Long> {

    List<LearningDiagnosisHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<LearningDiagnosisHistory> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<LearningDiagnosisHistory> findTop50ByOrderByCreatedAtDesc();

    long countByLearningStyle(String learningStyle);

    /** Backs LearningDiagnosisStatistics -- computed in the database rather than pulled into
     * memory and averaged in Java, since this table is expected to grow without bound (one
     * row per LearningDiagnosisEngine#diagnose call ever made). */
    @Query("SELECT AVG(h.confidenceOverall) FROM LearningDiagnosisHistory h")
    Double averageConfidenceOverall();

    @Query("SELECT AVG(h.sourceReliability) FROM LearningDiagnosisHistory h")
    Double averageSourceReliability();

    @Query("SELECT AVG(h.classificationConsistency) FROM LearningDiagnosisHistory h")
    Double averageClassificationConsistency();

    /** One [style, count] pair per distinct learningStyle value observed so far. */
    @Query("SELECT h.learningStyle, COUNT(h) FROM LearningDiagnosisHistory h GROUP BY h.learningStyle")
    List<Object[]> learningStyleDistributionRaw();

    /** One [foundation, count] pair per distinct learningFoundation value observed so far. */
    @Query("SELECT h.learningFoundation, COUNT(h) FROM LearningDiagnosisHistory h GROUP BY h.learningFoundation")
    List<Object[]> learningFoundationDistributionRaw();
}
