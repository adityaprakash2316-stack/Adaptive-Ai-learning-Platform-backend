package com.smart.tutor.repository;

import com.smart.tutor.model.RecommendationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RecommendationHistoryRepository extends JpaRepository<RecommendationHistory, Long> {

    List<RecommendationHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<RecommendationHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.scoreValue) FROM RecommendationHistory h")
    Double averageScoreValue();

    @Query("SELECT AVG(h.confidenceValue) FROM RecommendationHistory h")
    Double averageConfidenceValue();

    @Query("SELECT h.priority, COUNT(h) FROM RecommendationHistory h GROUP BY h.priority")
    List<Object[]> priorityDistributionRaw();
}
