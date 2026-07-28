package com.smart.tutor.repository;

import com.smart.tutor.model.RecommendationAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationAuditRepository extends JpaRepository<RecommendationAudit, Long> {

    List<RecommendationAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<RecommendationAudit> findTop50ByOrderByCreatedAtDesc();
}
