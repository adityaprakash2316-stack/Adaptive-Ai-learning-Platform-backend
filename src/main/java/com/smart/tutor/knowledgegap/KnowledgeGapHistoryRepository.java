package com.smart.tutor.knowledgegap;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface KnowledgeGapHistoryRepository extends JpaRepository<KnowledgeGapHistory, Long> {

    List<KnowledgeGapHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<KnowledgeGapHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.severityValue) FROM KnowledgeGapHistory h")
    Double averageSeverityValue();

    @Query("SELECT AVG(h.confidenceValue) FROM KnowledgeGapHistory h")
    Double averageConfidenceValue();

    @Query("SELECT h.severityBand, COUNT(h) FROM KnowledgeGapHistory h GROUP BY h.severityBand")
    List<Object[]> severityDistributionRaw();
}
