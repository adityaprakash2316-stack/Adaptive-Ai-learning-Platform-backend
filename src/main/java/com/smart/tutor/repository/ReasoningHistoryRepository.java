package com.smart.tutor.repository;

import com.smart.tutor.model.ReasoningHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReasoningHistoryRepository extends JpaRepository<ReasoningHistory, Long> {

    List<ReasoningHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ReasoningHistory> findBySessionIdOrderByCreatedAtDesc(Long sessionId);

    List<ReasoningHistory> findTop50ByOrderByCreatedAtDesc();

    long countByCurrentLearningState(String currentLearningState);

    /** Backs ReasoningStatistics -- computed in the database rather than pulled into memory
     * and averaged in Java, since this table is expected to grow without bound (one row per
     * ReasoningEngine#reason call ever made). */
    @Query("SELECT AVG(h.learningStability) FROM ReasoningHistory h")
    Double averageLearningStability();

    @Query("SELECT AVG(h.knowledgeReadiness) FROM ReasoningHistory h")
    Double averageKnowledgeReadiness();

    @Query("SELECT AVG(h.cognitiveReadiness) FROM ReasoningHistory h")
    Double averageCognitiveReadiness();

    @Query("SELECT AVG(h.confidenceOverall) FROM ReasoningHistory h")
    Double averageConfidenceOverall();

    /** One [state, count] pair per distinct currentLearningState value observed so far. */
    @Query("SELECT h.currentLearningState, COUNT(h) FROM ReasoningHistory h GROUP BY h.currentLearningState")
    List<Object[]> learningStateDistributionRaw();
}
