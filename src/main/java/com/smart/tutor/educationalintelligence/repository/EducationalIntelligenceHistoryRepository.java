package com.smart.tutor.educationalintelligence.repository;

import com.smart.tutor.educationalintelligence.entity.EducationalIntelligenceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EducationalIntelligenceHistoryRepository extends JpaRepository<EducationalIntelligenceHistory, Long> {

    List<EducationalIntelligenceHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Optional<EducationalIntelligenceHistory> findFirstByStudentIdOrderByCreatedAtDesc(Long studentId);

    boolean existsByStudentId(Long studentId);

    List<EducationalIntelligenceHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.educationalScoreValue) FROM EducationalIntelligenceHistory h")
    Double averageEducationalScoreValue();

    @Query("SELECT AVG(h.confidenceCompletenessRatio) FROM EducationalIntelligenceHistory h")
    Double averageConfidenceCompletenessRatio();

    @Query("SELECT h.educationalScoreBand, COUNT(h) FROM EducationalIntelligenceHistory h GROUP BY h.educationalScoreBand")
    List<Object[]> educationalScoreBandDistributionRaw();

    @Query("SELECT h.learningReadiness, COUNT(h) FROM EducationalIntelligenceHistory h GROUP BY h.learningReadiness")
    List<Object[]> learningReadinessDistributionRaw();
}
