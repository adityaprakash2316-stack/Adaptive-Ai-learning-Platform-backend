package com.smart.tutor.repository;

import com.smart.tutor.model.ReflectionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReflectionHistoryRepository extends JpaRepository<ReflectionHistory, Long> {

    List<ReflectionHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<ReflectionHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.reflectionScoreValue) FROM ReflectionHistory h")
    Double averageReflectionScoreValue();

    @Query("SELECT AVG(h.confidenceValue) FROM ReflectionHistory h")
    Double averageConfidenceValue();

    @Query("SELECT h.reflectionScoreBand, COUNT(h) FROM ReflectionHistory h GROUP BY h.reflectionScoreBand")
    List<Object[]> reflectionScoreBandDistributionRaw();
}
