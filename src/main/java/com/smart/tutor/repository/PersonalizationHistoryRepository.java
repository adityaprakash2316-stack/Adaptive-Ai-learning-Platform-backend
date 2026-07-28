package com.smart.tutor.repository;

import com.smart.tutor.model.PersonalizationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PersonalizationHistoryRepository extends JpaRepository<PersonalizationHistory, Long> {

    List<PersonalizationHistory> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<PersonalizationHistory> findTop50ByOrderByCreatedAtDesc();

    @Query("SELECT AVG(h.confidenceValue) FROM PersonalizationHistory h")
    Double averageConfidenceValue();

    @Query("SELECT h.learningStyle, COUNT(h) FROM PersonalizationHistory h GROUP BY h.learningStyle")
    List<Object[]> learningStyleDistributionRaw();

    @Query("SELECT h.preferredPace, COUNT(h) FROM PersonalizationHistory h GROUP BY h.preferredPace")
    List<Object[]> preferredPaceDistributionRaw();
}
